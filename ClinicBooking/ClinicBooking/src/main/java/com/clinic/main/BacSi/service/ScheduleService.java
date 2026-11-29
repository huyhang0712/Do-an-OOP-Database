package com.clinic.main.BacSi.service;

import com.clinic.DungChung.exception.BusinessException;
import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.model.Schedule;
import com.clinic.DungChung.service.ConfigKeys;
import com.clinic.DungChung.service.ConfigService;
import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.util.TransactionManager;
import com.clinic.main.BacSi.dao.AppointmentDAO;
import com.clinic.main.BacSi.dao.DoctorDAO;
import com.clinic.main.BacSi.dao.ScheduleDAO;
import com.clinic.main.BacSi.dao.impl.AppointmentDAOImpl;
import com.clinic.main.BacSi.dao.impl.DoctorDAOImpl;
import com.clinic.main.BacSi.dao.impl.ScheduleDAOImpl;
import com.clinic.main.BacSi.model.ScheduleSummary;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Quản lý ca làm việc của bác sĩ: xem, thêm, sửa, xóa. Giờ hoạt động, thời lượng tối thiểu và số ngày đăng ký trước
 * lấy từ SYSTEM_CONFIG. Ca đã có lịch hẹn chưa hủy thì không được sửa; ca còn lịch hẹn nào tham chiếu thì không được xóa.
 */
public class ScheduleService {

    private static final LocalTime DEFAULT_OPEN = LocalTime.of(8, 0);
    private static final LocalTime DEFAULT_CLOSE = LocalTime.of(17, 0);
    private static final int DEFAULT_MIN_SLOT_MINUTES = 30;
    private static final int MAX_PATIENTS_LIMIT = 500;
    private static final int MAX_RANGE_YEARS = 5;

    private final ProfileService profileService;
    private final DoctorDAO doctorDAO;
    private final ScheduleDAO scheduleDAO;
    private final AppointmentDAO appointmentDAO;
    private final ConfigService configService;

    public ScheduleService() {
        this(new ProfileService(), new DoctorDAOImpl(), new ScheduleDAOImpl(), new AppointmentDAOImpl(),
                new ConfigService());
    }

    public ScheduleService(ProfileService profileService, DoctorDAO doctorDAO, ScheduleDAO scheduleDAO,
                           AppointmentDAO appointmentDAO, ConfigService configService) {
        this.profileService = profileService;
        this.doctorDAO = doctorDAO;
        this.scheduleDAO = scheduleDAO;
        this.appointmentDAO = appointmentDAO;
        this.configService = configService;
    }

    /** Các ca của bác sĩ đang đăng nhập trong khoảng ngày. */
    public List<ScheduleSummary> listSchedules(int userId, LocalDate from, LocalDate to) throws ServiceException {
        if (from == null || to == null || from.isAfter(to)) {
            throw new ValidationException("Khoảng ngày không hợp lệ: ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
        }
        if (from.plusYears(MAX_RANGE_YEARS).isBefore(to)) {
            throw new ValidationException("Khoảng tra cứu tối đa là " + MAX_RANGE_YEARS + " năm.");
        }
        int doctorId = profileService.requireDoctor(userId).getDoctor().getDoctorId();
        return scheduleDAO.findByDoctor(doctorId, from, to);
    }

    /** Thêm ca mới; ca không được trùng giờ với ca khác của cùng bác sĩ. */
    public void create(int userId, LocalDate workDate, LocalTime start, LocalTime end, int maxPatients)
            throws ServiceException {
        final Schedule s = validate(workDate, start, end, maxPatients);
        final int doctorId = profileService.requireDoctor(userId).getDoctor().getDoctorId();
        s.setDoctorId(doctorId);

        TransactionManager.execute(conn -> {
            // Khóa dòng bác sĩ để hai lần thêm ca cùng lúc không cùng vượt qua bước kiểm tra trùng giờ
            if (!doctorDAO.lockById(conn, doctorId)) {
                throw new BusinessException("Không tìm thấy hồ sơ bác sĩ.");
            }
            ensureNoOverlap(conn, s, 0);
            scheduleDAO.insert(conn, s);
            return null;
        });
    }

    /** Sửa ca: chỉ khi ca chưa bắt đầu và chưa có lịch hẹn nào chưa hủy. */
    public void update(int userId, int scheduleId, LocalDate workDate, LocalTime start, LocalTime end,
                       int maxPatients) throws ServiceException {
        final Schedule s = validate(workDate, start, end, maxPatients);
        final int doctorId = profileService.requireDoctor(userId).getDoctor().getDoctorId();
        s.setScheduleId(scheduleId);
        s.setDoctorId(doctorId);

        TransactionManager.execute(conn -> {
            if (!doctorDAO.lockById(conn, doctorId)) {
                throw new BusinessException("Không tìm thấy hồ sơ bác sĩ.");
            }
            Schedule current = scheduleDAO.lockByDoctor(conn, doctorId, scheduleId);
            if (current == null) {
                throw new BusinessException("Ca làm việc không còn tồn tại, vui lòng tải lại danh sách.");
            }
            if (!LocalDateTime.of(current.getWorkDate(), current.getStartTime()).isAfter(LocalDateTime.now())) {
                throw new BusinessException("Không thể sửa ca đã bắt đầu hoặc đã qua.");
            }
            if (appointmentDAO.existsBySchedule(conn, scheduleId, false)) {
                throw new BusinessException("Ca đã có lịch hẹn chưa hủy nên không thể sửa. "
                        + "Hãy hủy hoặc dời các lịch hẹn trước.");
            }
            ensureNoOverlap(conn, s, scheduleId);
            if (!scheduleDAO.update(conn, s)) {
                throw new BusinessException("Không cập nhật được ca làm việc, vui lòng tải lại danh sách.");
            }
            return null;
        });
    }

    /** Xóa ca: chỉ khi chưa có lịch hẹn nào (kể cả đã hủy) tham chiếu tới ca. */
    public void delete(int userId, int scheduleId) throws ServiceException {
        final int doctorId = profileService.requireDoctor(userId).getDoctor().getDoctorId();
        TransactionManager.execute(conn -> {
            Schedule current = scheduleDAO.lockByDoctor(conn, doctorId, scheduleId);
            if (current == null) {
                throw new BusinessException("Ca làm việc không còn tồn tại, vui lòng tải lại danh sách.");
            }
            if (appointmentDAO.existsBySchedule(conn, scheduleId, true)) {
                throw new BusinessException("Chỉ xóa được ca chưa có lịch hẹn nào tham chiếu tới.");
            }
            if (!scheduleDAO.delete(conn, doctorId, scheduleId)) {
                throw new BusinessException("Không xóa được ca làm việc, vui lòng tải lại danh sách.");
            }
            return null;
        });
    }

    // ---------------------------------------------------------------------- helpers

    private Schedule validate(LocalDate workDate, LocalTime start, LocalTime end, int maxPatients)
            throws ValidationException {
        if (workDate == null || start == null || end == null) {
            throw new ValidationException("Vui lòng nhập ngày, giờ bắt đầu và giờ kết thúc.");
        }
        int advanceDays = Math.max(0, configService.getInt(ConfigKeys.SCHEDULE_MIN_ADVANCE_DAYS, 0));
        if (workDate.isBefore(LocalDate.now())) {
            throw new ValidationException("Không thể tạo hoặc sửa ca làm việc vào ngày đã qua ("
                    + com.clinic.DungChung.util.Format.date(workDate) + "). Vui lòng chọn từ hôm nay trở đi.");
        }
        if (workDate.isBefore(LocalDate.now().plusDays(advanceDays))) {
            throw new ValidationException("Ca làm việc phải đăng ký trước ít nhất " + advanceDays + " ngày.");
        }
        if (!LocalDateTime.of(workDate, start).isAfter(LocalDateTime.now())) {
            throw new ValidationException("Không thể tạo hoặc sửa ca làm việc đã qua giờ bắt đầu.");
        }
        if (!start.isBefore(end)) {
            throw new ValidationException("Giờ bắt đầu phải sớm hơn giờ kết thúc.");
        }
        int minMinutes = configService.getInt(ConfigKeys.MIN_SLOT_MINUTES, DEFAULT_MIN_SLOT_MINUTES);
        if (Duration.between(start, end).toMinutes() < minMinutes) {
            throw new ValidationException("Thời lượng ca phải ít nhất " + minMinutes + " phút.");
        }
        LocalTime open = configService.getTime(ConfigKeys.WORK_OPEN_TIME, DEFAULT_OPEN);
        LocalTime close = configService.getTime(ConfigKeys.WORK_CLOSE_TIME, DEFAULT_CLOSE);
        if (start.isBefore(open) || end.isAfter(close)) {
            throw new ValidationException("Ca làm việc phải nằm trong giờ hoạt động của phòng khám ("
                    + Format.time(open) + " - " + Format.time(close) + ").");
        }
        int maxAllowed = Math.max(1, configService.getInt(ConfigKeys.MAX_PATIENTS_PER_SLOT, MAX_PATIENTS_LIMIT));
        if (maxPatients < 1 || maxPatients > maxAllowed) {
            throw new ValidationException("Số bệnh nhân tối đa mỗi ca phải từ 1 đến " + maxAllowed
                    + " (theo cấu hình phòng khám).");
        }
        Schedule s = new Schedule();
        s.setWorkDate(workDate);
        s.setStartTime(start);
        s.setEndTime(end);
        s.setMaxPatients(maxPatients);
        return s;
    }

    private void ensureNoOverlap(java.sql.Connection conn, Schedule s, int excludeScheduleId)
            throws BusinessException {
        if (scheduleDAO.existsOverlap(conn, s.getDoctorId(), s.getWorkDate(), s.getStartTime(), s.getEndTime(),
                excludeScheduleId)) {
            throw new BusinessException("Khung giờ này bị trùng với một ca làm việc khác của bạn.");
        }
    }
}

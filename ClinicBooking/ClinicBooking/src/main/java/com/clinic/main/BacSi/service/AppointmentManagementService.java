package com.clinic.main.BacSi.service;

import com.clinic.DungChung.exception.BusinessException;
import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.model.AppointmentHistory;
import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.DungChung.model.Schedule;
import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.util.TransactionManager;
import com.clinic.DungChung.util.Validator;
import com.clinic.main.BacSi.dao.AppointmentDAO;
import com.clinic.main.BacSi.dao.AppointmentHistoryDAO;
import com.clinic.main.BacSi.dao.ScheduleDAO;
import com.clinic.main.BacSi.dao.impl.AppointmentDAOImpl;
import com.clinic.main.BacSi.dao.impl.AppointmentHistoryDAOImpl;
import com.clinic.main.BacSi.dao.impl.ScheduleDAOImpl;
import com.clinic.main.BacSi.model.DoctorAppointment;
import com.clinic.main.BacSi.model.ScheduleSummary;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Quản lý lịch hẹn của bác sĩ: xem danh sách cần khám, bắt đầu khám, hủy và dời lịch.
 * Mọi thay đổi trạng thái ghi APPOINTMENT_HISTORY trong cùng transaction; bác sĩ chỉ thao tác được lịch của chính mình.
 */
public class AppointmentManagementService {

    private static final int MAX_REASON_LENGTH = 500;
    /** Cho phép bắt đầu khám sớm tối đa số phút này so với giờ bắt đầu ca. */
    private static final int START_EARLY_MINUTES = 30;
    private static final int RESCHEDULE_LOOKAHEAD_DAYS = 365;
    private static final int MAX_RANGE_YEARS = 5;

    /** Kết quả dời lịch: lịch hẹn trước khi dời và ca mới, dùng để gửi thông báo cho bệnh nhân. */
    public static final class RescheduleResult {
        private final DoctorAppointment before;
        private final Schedule target;

        public RescheduleResult(DoctorAppointment before, Schedule target) {
            this.before = before;
            this.target = target;
        }

        public DoctorAppointment getBefore() {
            return before;
        }

        public Schedule getTarget() {
            return target;
        }
    }

    private final AppointmentDAO appointmentDAO;
    private final AppointmentHistoryDAO historyDAO;
    private final ScheduleDAO scheduleDAO;
    private final ProfileService profileService;

    public AppointmentManagementService() {
        this(new AppointmentDAOImpl(), new AppointmentHistoryDAOImpl(), new ScheduleDAOImpl(),
                new ProfileService());
    }

    public AppointmentManagementService(AppointmentDAO appointmentDAO, AppointmentHistoryDAO historyDAO,
                                        ScheduleDAO scheduleDAO, ProfileService profileService) {
        this.appointmentDAO = appointmentDAO;
        this.historyDAO = historyDAO;
        this.scheduleDAO = scheduleDAO;
        this.profileService = profileService;
    }

    /** Lịch hẹn cần khám ("Đã xác nhận" và "Đang khám") của bác sĩ trong khoảng ngày. */
    public List<DoctorAppointment> listExamQueue(int userId, LocalDate from, LocalDate to) throws ServiceException {
        if (from == null || to == null || from.isAfter(to)) {
            throw new ValidationException("Khoảng ngày không hợp lệ: ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
        }
        if (from.plusYears(MAX_RANGE_YEARS).isBefore(to)) {
            throw new ValidationException("Khoảng tra cứu tối đa là " + MAX_RANGE_YEARS + " năm.");
        }
        int doctorId = doctorId(userId);
        List<DoctorAppointment> queue = new ArrayList<>();
        for (DoctorAppointment a : appointmentDAO.findByDoctor(doctorId, from, to)) {
            if (a.getStatus() == AppointmentStatus.CONFIRMED || a.getStatus() == AppointmentStatus.IN_PROGRESS) {
                queue.add(a);
            }
        }
        return queue;
    }

    /** Bắt đầu khám: "Đã xác nhận" → "Đang khám". Lịch đã ở trạng thái "Đang khám" thì giữ nguyên. */
    public void startExam(int userId, int appointmentId) throws ServiceException {
        final int doctorId = doctorId(userId);
        TransactionManager.execute(conn -> {
            DoctorAppointment info = lockOwned(conn, doctorId, appointmentId);
            if (info.getStatus() == AppointmentStatus.IN_PROGRESS) {
                return null;
            }
            if (!info.getStatus().canTransitionTo(AppointmentStatus.IN_PROGRESS)) {
                throw new BusinessException("Chỉ bắt đầu khám được với lịch ở trạng thái \"Đã xác nhận\".");
            }
            if (info.getWorkDate().isAfter(LocalDate.now())) {
                throw new BusinessException("Chưa đến ngày khám (" + Format.date(info.getWorkDate())
                        + "), không thể bắt đầu khám.");
            }
            if (LocalDateTime.now().plusMinutes(START_EARLY_MINUTES).isBefore(info.getStart())) {
                throw new BusinessException("Chưa đến giờ khám (" + Format.time(info.getStartTime())
                        + "). Chỉ được bắt đầu khám sớm tối đa " + START_EARLY_MINUTES + " phút.");
            }
            if (!appointmentDAO.updateStatus(conn, appointmentId, AppointmentStatus.CONFIRMED,
                    AppointmentStatus.IN_PROGRESS)) {
                throw new BusinessException("Lịch hẹn vừa được thay đổi, vui lòng tải lại danh sách.");
            }
            saveHistory(conn, appointmentId, userId, AppointmentStatus.CONFIRMED, AppointmentStatus.IN_PROGRESS,
                    "Bác sĩ bắt đầu khám.");
            return null;
        });
    }

    /**
     * Hủy lịch "Đã xác nhận", bắt buộc có lý do.
     *
     * @return lịch hẹn vừa hủy (dùng để gửi thông báo cho bệnh nhân)
     */
    public DoctorAppointment cancel(int userId, int appointmentId, String reason) throws ServiceException {
        final String why = requireReason(reason, "Vui lòng nhập lý do hủy lịch.");
        final int doctorId = doctorId(userId);
        DoctorAppointment cancelled = TransactionManager.execute(conn -> {
            DoctorAppointment info = lockConfirmed(conn, doctorId, appointmentId);
            if (!appointmentDAO.updateStatus(conn, appointmentId, AppointmentStatus.CONFIRMED,
                    AppointmentStatus.CANCELLED)) {
                throw new BusinessException("Lịch hẹn vừa được thay đổi, vui lòng tải lại danh sách.");
            }
            saveHistory(conn, appointmentId, userId, AppointmentStatus.CONFIRMED, AppointmentStatus.CANCELLED,
                    "Bác sĩ hủy lịch. Lý do: " + why);
            return info;
        });
        return cancelled;
    }

    /** Các ca còn chỗ, chưa bắt đầu của chính bác sĩ (trừ ca hiện tại của lịch hẹn) để chọn khi dời lịch. */
    public List<ScheduleSummary> findSlotsForReschedule(int userId, int appointmentId) throws ServiceException {
        int doctorId = doctorId(userId);
        DoctorAppointment current = appointmentDAO.findById(doctorId, appointmentId);
        if (current == null) {
            throw new BusinessException("Không tìm thấy lịch hẹn.");
        }
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        List<ScheduleSummary> result = new ArrayList<>();
        for (ScheduleSummary s : scheduleDAO.findByDoctor(doctorId, today, today.plusDays(RESCHEDULE_LOOKAHEAD_DAYS))) {
            if (s.isAvailable() && s.getStart().isAfter(now)
                    && s.getSchedule().getScheduleId() != current.getScheduleId()) {
                result.add(s);
            }
        }
        return result;
    }

    /**
     * Dời lịch "Đã xác nhận" sang ca khác của chính bác sĩ: ca mới phải chưa bắt đầu, còn chỗ và không trùng giờ
     * với lịch khác của bệnh nhân; bắt buộc có lý do. Lịch vẫn ở trạng thái "Đã xác nhận".
     */
    public RescheduleResult reschedule(int userId, int appointmentId, int newScheduleId, String reason)
            throws ServiceException {
        final String why = requireReason(reason, "Vui lòng nhập lý do dời lịch.");
        final int doctorId = doctorId(userId);
        RescheduleResult done = TransactionManager.execute(conn -> {
            DoctorAppointment info = lockConfirmed(conn, doctorId, appointmentId);
            if (info.getScheduleId() == newScheduleId) {
                throw new ValidationException("Ca mới phải khác ca hiện tại của lịch hẹn.");
            }
            Schedule locked = scheduleDAO.lockByDoctor(conn, doctorId, newScheduleId);
            if (locked == null) {
                throw new BusinessException("Ca mới không tồn tại hoặc không phải ca làm việc của bạn.");
            }
            LocalDateTime newStart = LocalDateTime.of(locked.getWorkDate(), locked.getStartTime());
            if (!newStart.isAfter(LocalDateTime.now())) {
                throw new BusinessException("Không thể dời sang ca đã qua giờ bắt đầu.");
            }
            if (appointmentDAO.countActiveBySchedule(conn, newScheduleId) >= locked.getMaxPatients()) {
                throw new BusinessException("Ca mới đã đủ số bệnh nhân, vui lòng chọn ca khác.");
            }
            if (appointmentDAO.existsOverlap(conn, info.getPatientId(), locked.getWorkDate(),
                    locked.getStartTime(), locked.getEndTime(), appointmentId)) {
                throw new BusinessException("Bệnh nhân đã có lịch hẹn khác trùng khung giờ của ca mới.");
            }
            if (!appointmentDAO.updateSchedule(conn, appointmentId, newScheduleId, AppointmentStatus.CONFIRMED)) {
                throw new BusinessException("Lịch hẹn vừa được thay đổi, vui lòng tải lại danh sách.");
            }
            String detail = "Bác sĩ dời lịch từ " + Format.dateTime(info.getStart()) + " sang "
                    + Format.dateTime(newStart) + ". Lý do: " + why;
            saveHistory(conn, appointmentId, userId, AppointmentStatus.CONFIRMED, AppointmentStatus.CONFIRMED, detail);
            return new RescheduleResult(info, locked);
        });
        return done;
    }

    // ---------------------------------------------------------------------- helpers

    private int doctorId(int userId) throws ServiceException {
        return profileService.requireDoctor(userId).getDoctor().getDoctorId();
    }

    private String requireReason(String reason, String emptyMessage) throws ValidationException {
        if (Validator.isBlank(reason)) {
            throw new ValidationException(emptyMessage);
        }
        if (reason.trim().length() > MAX_REASON_LENGTH) {
            throw new ValidationException("Lý do tối đa " + MAX_REASON_LENGTH + " ký tự.");
        }
        return reason.trim();
    }

    /** Đọc và khóa lịch hẹn; phải thuộc ca của bác sĩ này. */
    private DoctorAppointment lockOwned(java.sql.Connection conn, int doctorId, int appointmentId)
            throws BusinessException {
        DoctorAppointment info = appointmentDAO.findForUpdate(conn, doctorId, appointmentId);
        if (info == null) {
            throw new BusinessException("Không tìm thấy lịch hẹn.");
        }
        return info;
    }

    /** Đọc và khóa lịch hẹn; phải thuộc bác sĩ này và đang "Đã xác nhận". */
    private DoctorAppointment lockConfirmed(java.sql.Connection conn, int doctorId, int appointmentId)
            throws BusinessException {
        DoctorAppointment info = lockOwned(conn, doctorId, appointmentId);
        if (info.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BusinessException("Chỉ thao tác được với lịch hẹn ở trạng thái \"Đã xác nhận\".");
        }
        return info;
    }

    private void saveHistory(java.sql.Connection conn, int appointmentId, int userId,
                             AppointmentStatus oldStatus, AppointmentStatus newStatus, String reason) {
        AppointmentHistory h = new AppointmentHistory();
        h.setAppointmentId(appointmentId);
        h.setChangedId(userId);
        h.setOldStatus(oldStatus);
        h.setNewStatus(newStatus);
        h.setReason(reason);
        historyDAO.insert(conn, h);
    }
}

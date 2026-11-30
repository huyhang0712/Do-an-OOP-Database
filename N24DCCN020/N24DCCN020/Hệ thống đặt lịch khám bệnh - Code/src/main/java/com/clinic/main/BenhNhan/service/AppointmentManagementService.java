package com.clinic.main.BenhNhan.service;

import com.clinic.DungChung.exception.BusinessException;
import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.model.AppointmentHistory;
import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.DungChung.model.Patient;
import com.clinic.DungChung.model.Schedule;
import com.clinic.DungChung.service.ConfigKeys;
import com.clinic.DungChung.service.ConfigService;
import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.util.TransactionManager;
import com.clinic.main.BenhNhan.dao.AppointmentDAO;
import com.clinic.main.BenhNhan.dao.AppointmentHistoryDAO;
import com.clinic.main.BenhNhan.dao.ScheduleDAO;
import com.clinic.main.BenhNhan.dao.impl.AppointmentDAOImpl;
import com.clinic.main.BenhNhan.dao.impl.AppointmentHistoryDAOImpl;
import com.clinic.main.BenhNhan.dao.impl.ScheduleDAOImpl;
import com.clinic.main.BenhNhan.model.AppointmentInfo;
import com.clinic.main.BenhNhan.model.AppointmentServiceLine;
import com.clinic.main.BenhNhan.model.ScheduleSlot;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Quản lý lịch hẹn của bệnh nhân: xem danh sách, hủy lịch và dời lịch.
 * Hủy/dời ghi APPOINTMENT_HISTORY trong cùng transaction với việc cập nhật lịch hẹn.
 */
public class AppointmentManagementService {

    private static final int DEFAULT_MIN_HOURS = 2;
    private static final int MAX_REASON_LENGTH = 500;
    private static final String HOTLINE_HINT = " Vui lòng liên hệ hotline để được hỗ trợ.";

    private final AppointmentDAO appointmentDAO;
    private final AppointmentHistoryDAO historyDAO;
    private final ScheduleDAO scheduleDAO;
    private final AccountService accountService;
    private final ConfigService configService;

    public AppointmentManagementService() {
        this(new AppointmentDAOImpl(), new AppointmentHistoryDAOImpl(), new ScheduleDAOImpl(),
                new AccountService(), new ConfigService());
    }

    public AppointmentManagementService(AppointmentDAO appointmentDAO, AppointmentHistoryDAO historyDAO,
                                        ScheduleDAO scheduleDAO, AccountService accountService,
                                        ConfigService configService) {
        this.appointmentDAO = appointmentDAO;
        this.historyDAO = historyDAO;
        this.scheduleDAO = scheduleDAO;
        this.accountService = accountService;
        this.configService = configService;
    }

    /** Lịch hẹn của tài khoản đang đăng nhập (chỉ của chính bệnh nhân này). */
    public List<AppointmentInfo> listMyAppointments(int userId) throws ServiceException {
        Patient patient = accountService.requirePatient(userId);
        return appointmentDAO.findByPatient(patient.getPatientId());
    }

    /** Các dịch vụ đã chọn của một lịch hẹn (chỉ lịch của chính bệnh nhân này). */
    public List<AppointmentServiceLine> listServices(int userId, int appointmentId) throws ServiceException {
        Patient patient = accountService.requirePatient(userId);
        AppointmentInfo info = appointmentDAO.findOwnedInfo(patient.getPatientId(), appointmentId);
        if (info == null) {
            throw new BusinessException("Không tìm thấy lịch hẹn.");
        }
        return appointmentDAO.findServices(appointmentId);
    }

    /** Hủy lịch: chỉ khi "Đã xác nhận", đủ số giờ tối thiểu trước giờ khám và bắt buộc có lý do. */
    public void cancel(int userId, int appointmentId, String reason) throws ServiceException {
        final String why = requireReason(reason, "Vui lòng nhập lý do hủy lịch.");
        final Patient patient = accountService.requirePatient(userId);
        final int minHours = configService.getInt(ConfigKeys.CANCEL_MIN_HOURS, DEFAULT_MIN_HOURS);

        TransactionManager.execute(conn -> {
            AppointmentInfo info = ownedConfirmed(conn, patient, appointmentId);
            ensureEnoughTime(info, minHours, "hủy");
            if (!appointmentDAO.updateStatus(conn, appointmentId, AppointmentStatus.CONFIRMED, AppointmentStatus.CANCELLED)) {
                throw new BusinessException("Lịch hẹn vừa được thay đổi, vui lòng tải lại danh sách.");
            }
            saveHistory(conn, appointmentId, userId, AppointmentStatus.CANCELLED, "Bệnh nhân hủy lịch. Lý do: " + why);
            return null;
        });
    }

    /** Các ca còn chỗ của cùng bác sĩ trong ngày {@code date}, để bệnh nhân chọn khi dời lịch. */
    public List<ScheduleSlot> findSlotsForReschedule(int userId, int appointmentId, LocalDate date)
            throws ServiceException {
        if (date == null) {
            throw new ValidationException("Vui lòng chọn ngày khám mới.");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException("Ngày khám không được ở quá khứ.");
        }
        Patient patient = accountService.requirePatient(userId);
        AppointmentInfo current = appointmentDAO.findOwnedInfo(patient.getPatientId(), appointmentId);
        if (current == null) {
            throw new BusinessException("Không tìm thấy lịch hẹn.");
        }
        List<ScheduleSlot> result = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (ScheduleSlot s : scheduleDAO.findSlots(current.getDoctorId(), null, date, date)) {
            if (s.isAvailable() && s.getStart().isAfter(now) && s.getSchedule().getScheduleId() != current.getScheduleId()) {
                result.add(s);
            }
        }
        return result;
    }

    /**
     * Dời lịch sang ca khác của cùng bác sĩ: chỉ khi "Đã xác nhận", đủ số giờ tối thiểu,
     * ca mới còn chỗ và khác ca cũ; bắt buộc có lý do. Lịch vẫn ở trạng thái "Đã xác nhận".
     */
    public void reschedule(int userId, int appointmentId, int newScheduleId, String reason) throws ServiceException {
        final String why = requireReason(reason, "Vui lòng nhập lý do dời lịch.");
        final Patient patient = accountService.requirePatient(userId);
        final int minHours = configService.getInt(ConfigKeys.RESCHEDULE_MIN_HOURS, DEFAULT_MIN_HOURS);

        final ScheduleSlot target = scheduleDAO.findSlotById(newScheduleId);
        if (target == null) {
            throw new BusinessException("Ca khám mới không tồn tại hoặc bác sĩ đã ngừng hoạt động.");
        }
        if (!target.getStart().isAfter(LocalDateTime.now())) {
            throw new ValidationException("Không thể dời sang ca đã qua giờ bắt đầu.");
        }

        TransactionManager.execute(conn -> {
            AppointmentInfo info = ownedConfirmed(conn, patient, appointmentId);
            ensureEnoughTime(info, minHours, "dời");
            if (info.getScheduleId() == newScheduleId) {
                throw new ValidationException("Khung giờ mới phải khác khung giờ hiện tại.");
            }
            if (target.getSchedule().getDoctorId() != info.getDoctorId()) {
                throw new BusinessException("Chỉ có thể dời sang ca khám khác của cùng bác sĩ.");
            }
            Schedule locked = scheduleDAO.lockById(conn, newScheduleId);
            if (locked == null) {
                throw new BusinessException("Ca khám mới không tồn tại.");
            }
            if (!scheduleDAO.isBookable(conn, newScheduleId)) {
                throw new BusinessException("Bác sĩ hiện không nhận lịch ở ca mới. Vui lòng chọn ca khác.");
            }
            if (appointmentDAO.countActiveBySchedule(conn, newScheduleId) >= locked.getMaxPatients()) {
                throw new BusinessException("Ca khám mới vừa hết chỗ, vui lòng chọn ca khác.");
            }
            if (appointmentDAO.existsOverlap(conn, patient.getPatientId(), locked.getWorkDate(),
                    locked.getStartTime(), locked.getEndTime(), appointmentId)) {
                throw new BusinessException("Bạn đã có lịch hẹn khác trùng khung giờ này. Vui lòng chọn khung giờ khác.");
            }
            if (!appointmentDAO.updateSchedule(conn, appointmentId, newScheduleId, AppointmentStatus.CONFIRMED)) {
                throw new BusinessException("Lịch hẹn vừa được thay đổi, vui lòng tải lại danh sách.");
            }
            String detail = "Bệnh nhân dời lịch từ " + Format.dateTime(info.getStart()) + " sang "
                    + Format.dateTime(target.getStart()) + ". Lý do: " + why;
            saveHistory(conn, appointmentId, userId, AppointmentStatus.CONFIRMED, detail);
            return null;
        });
    }

    // ---------------------------------------------------------------------- helpers

    private String requireReason(String reason, String emptyMessage) throws ValidationException {
        if (reason == null || reason.trim().isEmpty()) {
            throw new ValidationException(emptyMessage);
        }
        if (reason.trim().length() > MAX_REASON_LENGTH) {
            throw new ValidationException("Lý do tối đa " + MAX_REASON_LENGTH + " ký tự.");
        }
        return reason.trim();
    }

    /** Đọc và khóa lịch hẹn; phải là của bệnh nhân này và đang "Đã xác nhận". */
    private AppointmentInfo ownedConfirmed(java.sql.Connection conn, Patient patient, int appointmentId)
            throws BusinessException {
        AppointmentInfo info = appointmentDAO.findInfoForUpdate(conn, appointmentId);
        if (info == null || info.getPatientId() != patient.getPatientId()) {
            throw new BusinessException("Không tìm thấy lịch hẹn.");
        }
        if (info.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BusinessException("Chỉ thao tác được với lịch hẹn ở trạng thái \"Đã xác nhận\".");
        }
        return info;
    }

    private void ensureEnoughTime(AppointmentInfo info, int minHours, String action) throws BusinessException {
        if (LocalDateTime.now().plusHours(minHours).isAfter(info.getStart())) {
            throw new BusinessException("Chỉ được " + action + " lịch trước giờ khám tối thiểu " + minHours + " giờ." + HOTLINE_HINT);
        }
    }

    private void saveHistory(java.sql.Connection conn, int appointmentId, int userId,
                             AppointmentStatus newStatus, String reason) {
        AppointmentHistory h = new AppointmentHistory();
        h.setAppointmentId(appointmentId);
        h.setChangedId(userId);
        h.setOldStatus(AppointmentStatus.CONFIRMED);
        h.setNewStatus(newStatus);
        h.setReason(reason);
        historyDAO.insert(conn, h);
    }
}

package com.clinic.main.BenhNhan.service;

import com.clinic.DungChung.exception.BusinessException;
import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.model.Appointment;
import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.DungChung.model.Patient;
import com.clinic.DungChung.model.Schedule;
import com.clinic.DungChung.model.Service;
import com.clinic.DungChung.util.TransactionManager;
import com.clinic.main.BenhNhan.dao.AppointmentDAO;
import com.clinic.DungChung.model.AppointmentHistory;
import com.clinic.main.BenhNhan.dao.AppointmentHistoryDAO;
import com.clinic.main.BenhNhan.dao.impl.AppointmentHistoryDAOImpl;
import com.clinic.main.BenhNhan.dao.ScheduleDAO;
import com.clinic.main.BenhNhan.dao.ServiceDAO;
import com.clinic.main.BenhNhan.dao.impl.AppointmentDAOImpl;
import com.clinic.main.BenhNhan.dao.impl.ScheduleDAOImpl;
import com.clinic.main.BenhNhan.dao.impl.ServiceDAOImpl;
import com.clinic.main.BenhNhan.model.ScheduleSlot;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Nghiệp vụ đặt lịch khám: tìm khung giờ trống, tính chi phí dự kiến và xác nhận đặt lịch.
 */
public class BookingService {

    private static final int MAX_REASON_LENGTH = 500;

    private final ScheduleDAO scheduleDAO;
    private final ServiceDAO serviceDAO;
    private final AppointmentDAO appointmentDAO;
    private final AccountService accountService;
    private final AppointmentHistoryDAO historyDAO;

    public BookingService() {
        this(new ScheduleDAOImpl(), new ServiceDAOImpl(), new AppointmentDAOImpl(), new AccountService());
    }

    public BookingService(ScheduleDAO scheduleDAO, ServiceDAO serviceDAO, AppointmentDAO appointmentDAO,
                          AccountService accountService) {
        this(scheduleDAO, serviceDAO, appointmentDAO, accountService, new AppointmentHistoryDAOImpl());
    }

    public BookingService(ScheduleDAO scheduleDAO, ServiceDAO serviceDAO, AppointmentDAO appointmentDAO,
                          AccountService accountService, AppointmentHistoryDAO historyDAO) {
        this.scheduleDAO = scheduleDAO;
        this.serviceDAO = serviceDAO;
        this.appointmentDAO = appointmentDAO;
        this.accountService = accountService;
        this.historyDAO = historyDAO;
    }

    /**
     * Tìm các ca còn chỗ trong một ngày.
     * Nếu chưa chọn bác sĩ ({@code doctorId == null}) thì hệ thống gợi ý bác sĩ của chuyên khoa
     * còn nhiều chỗ trống nhất trong ngày đó và chỉ trả các ca của bác sĩ này.
     * Trả danh sách rỗng nếu đã hết ca.
     */
    public List<ScheduleSlot> findAvailableSlots(Integer specialtyId, Integer doctorId, LocalDate date)
            throws ServiceException {
        if (date == null) {
            throw new ValidationException("Vui lòng chọn ngày khám.");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException("Ngày khám không được ở quá khứ.");
        }
        if (doctorId == null && specialtyId == null) {
            throw new ValidationException("Vui lòng chọn chuyên khoa.");
        }
        List<ScheduleSlot> all = doctorId != null
                ? scheduleDAO.findSlots(doctorId, null, date, date)
                : scheduleDAO.findSlots(null, specialtyId, date, date);

        LocalDateTime now = LocalDateTime.now();
        Map<Integer, List<ScheduleSlot>> byDoctor = new LinkedHashMap<>();
        for (ScheduleSlot slot : all) {
            if (slot.isAvailable() && slot.getStart().isAfter(now)) {
                byDoctor.computeIfAbsent(slot.getSchedule().getDoctorId(), k -> new ArrayList<>()).add(slot);
            }
        }
        if (byDoctor.isEmpty()) {
            return new ArrayList<>();
        }
        if (doctorId != null) {
            return byDoctor.get(doctorId);
        }
        List<ScheduleSlot> best = null;
        int bestRemaining = -1;
        for (List<ScheduleSlot> slots : byDoctor.values()) {
            int remaining = 0;
            for (ScheduleSlot s : slots) {
                remaining += s.getRemaining();
            }
            if (remaining > bestRemaining) {
                bestRemaining = remaining;
                best = slots;
            }
        }
        return best;
    }

    /** Chi phí dự kiến = phí khám của bác sĩ + tổng đơn giá các dịch vụ đã chọn. */
    public BigDecimal estimateCost(ScheduleSlot slot, List<Service> services) {
        BigDecimal total = slot.getConsultationFee() == null ? BigDecimal.ZERO : slot.getConsultationFee();
        if (services != null) {
            for (Service s : services) {
                if (s.getPrice() != null) {
                    total = total.add(s.getPrice());
                }
            }
        }
        return total;
    }

    /**
     * Xác nhận đặt lịch cho bệnh nhân đang đăng nhập. Kiểm tra lại chỗ trống trong transaction
     * sau khi khóa ca khám để hai người đặt cùng lúc không làm ca vượt số bệnh nhân tối đa.
     */
    public Appointment book(int userId, int scheduleId, String reason, List<Integer> serviceIds)
            throws ServiceException {
        if (reason == null || reason.trim().isEmpty()) {
            throw new ValidationException("Vui lòng nhập lý do khám.");
        }
        if (reason.trim().length() > MAX_REASON_LENGTH) {
            throw new ValidationException("Lý do khám tối đa " + MAX_REASON_LENGTH + " ký tự.");
        }
        final Patient patient = accountService.requirePatient(userId);

        final ScheduleSlot info = scheduleDAO.findSlotById(scheduleId);
        if (info == null) {
            throw new BusinessException("Ca khám không tồn tại hoặc bác sĩ đã ngừng hoạt động.");
        }
        if (!info.getStart().isAfter(LocalDateTime.now())) {
            throw new ValidationException("Không thể đặt ca khám đã qua giờ bắt đầu.");
        }

        Set<Integer> uniqueIds = serviceIds == null ? new LinkedHashSet<>() : new LinkedHashSet<>(serviceIds);
        final List<Service> services = serviceDAO.findActiveByIds(uniqueIds);
        if (services.size() != uniqueIds.size()) {
            throw new BusinessException("Có dịch vụ không còn hoạt động, vui lòng chọn lại.");
        }

        final Appointment appointment = new Appointment();
        appointment.setPatientId(patient.getPatientId());
        appointment.setScheduleId(scheduleId);
        appointment.setReason(reason.trim());
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setEstCost(estimateCost(info, services));

        TransactionManager.execute(conn -> {
            // Lệnh đầu tiên trong transaction phải là lệnh khóa ca khám
            Schedule locked = scheduleDAO.lockById(conn, scheduleId);
            if (locked == null) {
                throw new BusinessException("Ca khám không tồn tại.");
            }
            // Kiểm tra lại trong transaction: bác sĩ/chuyên khoa còn hoạt động và tài khoản bác sĩ không bị khóa
            if (!scheduleDAO.isBookable(conn, scheduleId)) {
                throw new BusinessException("Bác sĩ hiện không nhận đặt lịch. Vui lòng chọn bác sĩ khác.");
            }
            int booked = appointmentDAO.countActiveBySchedule(conn, scheduleId);
            if (booked >= locked.getMaxPatients()) {
                throw new BusinessException("Ca khám vừa hết chỗ, vui lòng chọn ca khác.");
            }
            if (appointmentDAO.existsOverlap(conn, patient.getPatientId(), locked.getWorkDate(),
                    locked.getStartTime(), locked.getEndTime(), 0)) {
                throw new BusinessException("Bạn đã có lịch hẹn khác trùng khung giờ này. Vui lòng chọn khung giờ khác.");
            }
            int id = appointmentDAO.insert(conn, appointment);
            appointment.setAppointmentId(id);
            for (Service s : services) {
                appointmentDAO.insertService(conn, id, s.getServiceId(), s.getPrice());
            }
            // Ghi lịch sử trạng thái ban đầu trong cùng transaction (lỗi ở đây sẽ rollback cả việc đặt lịch)
            AppointmentHistory h = new AppointmentHistory();
            h.setAppointmentId(id);
            h.setChangedId(userId);
            h.setOldStatus(null);
            h.setNewStatus(AppointmentStatus.CONFIRMED);
            h.setReason("Bệnh nhân đặt lịch khám");
            historyDAO.insert(conn, h);
            return null;
        });
        return appointment;
    }
}

package com.clinic.main.BacSi.dao;

import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.main.BacSi.model.DoctorAppointment;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Truy cập bảng APPOINTMENT từ phía bác sĩ: chỉ đọc và đổi các lịch hẹn thuộc ca của bác sĩ đó.
 */
public interface AppointmentDAO {

    /** Lịch hẹn của bác sĩ trong khoảng ngày, theo thứ tự thời gian. */
    List<DoctorAppointment> findByDoctor(int doctorId, LocalDate from, LocalDate to);

    /** Một lịch hẹn của bác sĩ; trả null nếu không có hoặc lịch không thuộc bác sĩ. */
    DoctorAppointment findById(int doctorId, int appointmentId);

    /** Các lần hẹn của một bệnh nhân với bác sĩ, mới nhất trước. */
    List<DoctorAppointment> findByDoctorAndPatient(int doctorId, int patientId);

    /**
     * Khóa dòng lịch hẹn (FOR UPDATE) rồi đọc thông tin; trả null nếu không có hoặc lịch không thuộc bác sĩ.
     * Chỉ khóa dòng APPOINTMENT để không khóa lây sang SCHEDULE/DOCTOR.
     */
    DoctorAppointment findForUpdate(Connection conn, int doctorId, int appointmentId);

    /** Số lịch chưa hủy của ca (đọc hiện hành, dùng sau khi đã khóa ca). */
    int countActiveBySchedule(Connection conn, int scheduleId);

    /** Ca đã có lịch hẹn tham chiếu chưa (includeCancelled = true: tính cả lịch đã hủy). */
    boolean existsBySchedule(Connection conn, int scheduleId, boolean includeCancelled);

    /**
     * Bệnh nhân đã có lịch chưa hủy trùng khung giờ (giao nhau về thời gian, kể cả với bác sĩ khác) chưa.
     *
     * @param excludeAppointmentId bỏ qua lịch hẹn này (dùng khi dời lịch; truyền 0 nếu không cần)
     */
    boolean existsOverlap(Connection conn, int patientId, LocalDate workDate, LocalTime start, LocalTime end,
                          int excludeAppointmentId);

    /** Đổi trạng thái nếu trạng thái hiện tại đúng là {@code from}. */
    boolean updateStatus(Connection conn, int appointmentId, AppointmentStatus from, AppointmentStatus to);

    /** Chuyển lịch sang ca mới nếu trạng thái hiện tại đúng là {@code expected}. */
    boolean updateSchedule(Connection conn, int appointmentId, int newScheduleId, AppointmentStatus expected);
}

package com.clinic.main.BenhNhan.dao;

import com.clinic.DungChung.model.Appointment;
import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.main.BenhNhan.model.AppointmentInfo;
import com.clinic.main.BenhNhan.model.AppointmentServiceLine;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Truy cập bảng APPOINTMENT và APPOINTMENT_SERVICE.
 */
public interface AppointmentDAO {

    /** Thêm lịch hẹn trong transaction của conn; trả về appointment_id vừa sinh. */
    int insert(Connection conn, Appointment appointment);

    /** Thêm một dịch vụ vào lịch hẹn, lưu đơn giá tại thời điểm đặt. */
    void insertService(Connection conn, int appointmentId, int serviceId, BigDecimal unitPrice);

    /** Danh sách lịch hẹn của bệnh nhân, mới nhất trước. */
    List<AppointmentInfo> findByPatient(int patientId);

    /** Một lịch hẹn của đúng bệnh nhân này (null nếu không tồn tại hoặc thuộc người khác). */
    AppointmentInfo findOwnedInfo(int patientId, int appointmentId);

    /** Khóa dòng lịch hẹn (FOR UPDATE) rồi đọc thông tin; trả null nếu không có. Chỉ khóa dòng APPOINTMENT. */
    AppointmentInfo findInfoForUpdate(Connection conn, int appointmentId);

    /** Số lịch chưa hủy của ca khám (đọc hiện hành, dùng sau khi đã khóa ca). */
    int countActiveBySchedule(Connection conn, int scheduleId);

    /**
     * Bệnh nhân đã có lịch chưa hủy trùng khung giờ (giao nhau về thời gian, kể cả với bác sĩ khác) chưa.
     *
     * @param excludeAppointmentId bỏ qua lịch hẹn này (dùng khi dời lịch; truyền 0 nếu không cần)
     */
    boolean existsOverlap(Connection conn, int patientId, LocalDate workDate, LocalTime start, LocalTime end,
                          int excludeAppointmentId);

    /** Các dịch vụ đã chọn của một lịch hẹn. */
    List<AppointmentServiceLine> findServices(int appointmentId);

    /** Đổi trạng thái nếu trạng thái hiện tại đúng là {@code from}. */
    boolean updateStatus(Connection conn, int appointmentId, AppointmentStatus from, AppointmentStatus to);

    /** Chuyển lịch sang ca mới nếu trạng thái hiện tại đúng là {@code expected}. */
    boolean updateSchedule(Connection conn, int appointmentId, int newScheduleId, AppointmentStatus expected);
}

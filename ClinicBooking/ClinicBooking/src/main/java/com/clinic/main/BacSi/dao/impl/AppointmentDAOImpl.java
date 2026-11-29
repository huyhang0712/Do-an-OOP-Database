package com.clinic.main.BacSi.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.exception.DataAccessException;
import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.main.BacSi.dao.AppointmentDAO;
import com.clinic.main.BacSi.model.DoctorAppointment;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Cài đặt AppointmentDAO (phía bác sĩ) bằng JDBC + PreparedStatement.
 * Mọi truy vấn đều ràng buộc theo doctor_id của ca để bác sĩ chỉ thấy và đổi lịch hẹn của chính mình.
 */
public class AppointmentDAOImpl extends BaseDAO implements AppointmentDAO {

    private static final String SELECT_INFO =
            "SELECT a.appointment_id, a.schedule_id, a.patient_id, a.reason, a.status, "
                    + "pt.full_name AS patient_name, u.phone, u.email, "
                    + "s.work_date, s.start_time, s.end_time, mr.record_id "
                    + "FROM APPOINTMENT a "
                    + "JOIN SCHEDULE s ON s.schedule_id = a.schedule_id "
                    + "JOIN PATIENT pt ON pt.patient_id = a.patient_id "
                    + "LEFT JOIN [USER] u ON u.user_id = pt.user_id "
                    + "LEFT JOIN MEDICAL_RECORD mr ON mr.appointment_id = a.appointment_id ";

    private static final String SQL_BY_DOCTOR =
            SELECT_INFO + "WHERE s.doctor_id = ? AND s.work_date BETWEEN ? AND ? "
                    + "ORDER BY s.work_date, s.start_time, a.appointment_id";
    private static final String SQL_BY_ID = SELECT_INFO + "WHERE s.doctor_id = ? AND a.appointment_id = ?";
    private static final String SQL_BY_PATIENT =
            SELECT_INFO + "WHERE s.doctor_id = ? AND a.patient_id = ? ORDER BY s.work_date DESC, s.start_time DESC";
    // Chỉ khóa dòng APPOINTMENT (không JOIN) để không khóa lây sang SCHEDULE/DOCTOR và tránh deadlock khi dời lịch
    private static final String SQL_LOCK = "SELECT appointment_id FROM APPOINTMENT WITH (UPDLOCK, ROWLOCK) WHERE appointment_id = ?";

    @Override
    public List<DoctorAppointment> findByDoctor(int doctorId, LocalDate from, LocalDate to) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_DOCTOR)) {
            ps.setInt(1, doctorId);
            ps.setDate(2, Date.valueOf(from));
            ps.setDate(3, Date.valueOf(to));
            return readAll(ps);
        } catch (SQLException e) {
            throw wrap("đọc danh sách lịch hẹn", e);
        }
    }

    @Override
    public DoctorAppointment findById(int doctorId, int appointmentId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_ID)) {
            ps.setInt(1, doctorId);
            ps.setInt(2, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw wrap("đọc lịch hẹn", e);
        }
    }

    @Override
    public List<DoctorAppointment> findByDoctorAndPatient(int doctorId, int patientId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_PATIENT)) {
            ps.setInt(1, doctorId);
            ps.setInt(2, patientId);
            return readAll(ps);
        } catch (SQLException e) {
            throw wrap("đọc lịch sử khám của bệnh nhân", e);
        }
    }

    @Override
    public DoctorAppointment findForUpdate(Connection conn, int doctorId, int appointmentId) {
        try {
            // Lệnh khóa là lệnh đầu tiên; lệnh đọc sau đó thấy dữ liệu mới nhất đã commit
            try (PreparedStatement lock = conn.prepareStatement(SQL_LOCK)) {
                lock.setInt(1, appointmentId);
                try (ResultSet rs = lock.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_BY_ID)) {
                ps.setInt(1, doctorId);
                ps.setInt(2, appointmentId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? map(rs) : null;
                }
            }
        } catch (SQLException e) {
            throw wrap("đọc lịch hẹn", e);
        }
    }

    @Override
    public int countActiveBySchedule(Connection conn, int scheduleId) {
        // FOR UPDATE: bắt buộc đọc dữ liệu mới nhất đã commit, không dùng ảnh chụp cũ của transaction
        String sql = "SELECT COUNT(*) FROM APPOINTMENT WITH (UPDLOCK, ROWLOCK) WHERE schedule_id = ? AND status <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, scheduleId);
            ps.setString(2, AppointmentStatus.CANCELLED.getDbValue());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw wrap("đếm lịch hẹn của ca", e);
        }
    }

    @Override
    public boolean existsBySchedule(Connection conn, int scheduleId, boolean includeCancelled) {
        String sql = "SELECT TOP (1) 1 FROM APPOINTMENT WHERE schedule_id = ?" + (includeCancelled ? "" : " AND status <> ?");
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, scheduleId);
            if (!includeCancelled) {
                ps.setString(2, AppointmentStatus.CANCELLED.getDbValue());
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("kiểm tra lịch hẹn của ca", e);
        }
    }

    @Override
    public boolean existsOverlap(Connection conn, int patientId, LocalDate workDate, LocalTime start, LocalTime end,
                                 int excludeAppointmentId) {
        // Hai khoảng giờ giao nhau khi: bắt đầu_cũ < kết thúc_mới và kết thúc_cũ > bắt đầu_mới
        String sql = "SELECT TOP (1) 1 FROM APPOINTMENT a JOIN SCHEDULE s ON s.schedule_id = a.schedule_id "
                + "WHERE a.patient_id = ? AND a.status <> ? AND a.appointment_id <> ? "
                + "AND s.work_date = ? AND s.start_time < ? AND s.end_time > ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setString(2, AppointmentStatus.CANCELLED.getDbValue());
            ps.setInt(3, excludeAppointmentId);
            ps.setDate(4, Date.valueOf(workDate));
            ps.setTime(5, Time.valueOf(end));
            ps.setTime(6, Time.valueOf(start));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("kiểm tra trùng lịch của bệnh nhân", e);
        }
    }

    @Override
    public boolean updateStatus(Connection conn, int appointmentId, AppointmentStatus from, AppointmentStatus to) {
        String sql = "UPDATE APPOINTMENT SET status = ? WHERE appointment_id = ? AND status = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, to.getDbValue());
            ps.setInt(2, appointmentId);
            ps.setString(3, from.getDbValue());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("cập nhật trạng thái lịch hẹn", e);
        }
    }

    @Override
    public boolean updateSchedule(Connection conn, int appointmentId, int newScheduleId, AppointmentStatus expected) {
        String sql = "UPDATE APPOINTMENT SET schedule_id = ? WHERE appointment_id = ? AND status = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newScheduleId);
            ps.setInt(2, appointmentId);
            ps.setString(3, expected.getDbValue());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("dời lịch hẹn", e);
        }
    }

    private List<DoctorAppointment> readAll(PreparedStatement ps) throws SQLException {
        List<DoctorAppointment> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    private DoctorAppointment map(ResultSet rs) throws SQLException {
        DoctorAppointment a = new DoctorAppointment();
        a.setAppointmentId(rs.getInt("appointment_id"));
        a.setScheduleId(rs.getInt("schedule_id"));
        a.setPatientId(rs.getInt("patient_id"));
        a.setPatientName(rs.getString("patient_name"));
        a.setPhone(rs.getString("phone"));
        a.setEmail(rs.getString("email"));
        a.setWorkDate(getLocalDate(rs, "work_date"));
        a.setStartTime(getLocalTime(rs, "start_time"));
        a.setEndTime(getLocalTime(rs, "end_time"));
        try {
            a.setStatus(AppointmentStatus.fromDb(rs.getString("status")));
        } catch (IllegalArgumentException e) {
            throw new DataAccessException("Dữ liệu APPOINTMENT.status không hợp lệ: " + e.getMessage(), e);
        }
        a.setReason(rs.getString("reason"));
        a.setRecordId(rs.getInt("record_id"));
        return a;
    }
}

package com.clinic.main.BenhNhan.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.exception.DataAccessException;
import com.clinic.DungChung.model.Appointment;
import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.main.BenhNhan.dao.AppointmentDAO;
import com.clinic.main.BenhNhan.model.AppointmentInfo;
import com.clinic.main.BenhNhan.model.AppointmentServiceLine;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Cài đặt AppointmentDAO bằng JDBC + PreparedStatement.
 */
public class AppointmentDAOImpl extends BaseDAO implements AppointmentDAO {

    private static final String SQL_INSERT =
            "INSERT INTO APPOINTMENT (patient_id, schedule_id, reason, status, est_cost, note) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_SERVICE =
            "INSERT INTO APPOINTMENT_SERVICE (appointment_id, service_id, unit_price) VALUES (?, ?, ?)";

    private static final String SELECT_INFO =
            "SELECT a.appointment_id, a.patient_id, a.schedule_id, a.reason, a.status, a.est_cost, a.note, "
                    + "s.doctor_id, s.work_date, s.start_time, s.end_time, "
                    + "d.full_name AS doctor_name, sp.name AS specialty_name "
                    + "FROM APPOINTMENT a "
                    + "JOIN SCHEDULE s ON s.schedule_id = a.schedule_id "
                    + "JOIN DOCTOR d ON d.doctor_id = s.doctor_id "
                    + "JOIN SPECIALTY sp ON sp.specialty_id = d.specialty_id ";

    private static final String SQL_BY_PATIENT =
            SELECT_INFO + "WHERE a.patient_id = ? ORDER BY s.work_date DESC, s.start_time DESC";
    private static final String SQL_BY_ID = SELECT_INFO + "WHERE a.appointment_id = ?";
    // Chỉ khóa dòng APPOINTMENT (không JOIN) để không khóa lây sang SCHEDULE/DOCTOR và tránh deadlock khi dời lịch
    private static final String SQL_LOCK = "SELECT appointment_id FROM APPOINTMENT WITH (UPDLOCK, ROWLOCK) WHERE appointment_id = ?";
    private static final String SQL_SERVICES =
            "SELECT sv.name AS service_name, aps.unit_price FROM APPOINTMENT_SERVICE aps "
                    + "JOIN SERVICE sv ON sv.service_id = aps.service_id WHERE aps.appointment_id = ? ORDER BY sv.name";

    @Override
    public int insert(Connection conn, Appointment a) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getScheduleId());
            ps.setString(3, a.getReason());
            ps.setString(4, a.getStatus().getDbValue());
            ps.setBigDecimal(5, a.getEstCost());
            setNullableString(ps, 6, a.getNote());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new DataAccessException("Không lấy được appointment_id vừa tạo");
        } catch (SQLException e) {
            throw wrap("thêm lịch hẹn", e);
        }
    }

    @Override
    public void insertService(Connection conn, int appointmentId, int serviceId, BigDecimal unitPrice) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_SERVICE)) {
            ps.setInt(1, appointmentId);
            ps.setInt(2, serviceId);
            ps.setBigDecimal(3, unitPrice);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("thêm dịch vụ vào lịch hẹn", e);
        }
    }

    @Override
    public AppointmentInfo findOwnedInfo(int patientId, int appointmentId) {
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_BY_ID)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    AppointmentInfo info = map(rs);
                    return info.getPatientId() == patientId ? info : null;
                }
                return null;
            }
        } catch (SQLException e) {
            throw wrap("đọc lịch hẹn", e);
        }
    }

    @Override
    public List<AppointmentInfo> findByPatient(int patientId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_PATIENT)) {
            ps.setInt(1, patientId);
            List<AppointmentInfo> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw wrap("đọc danh sách lịch hẹn", e);
        }
    }

    @Override
    public AppointmentInfo findInfoForUpdate(Connection conn, int appointmentId) {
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
                ps.setInt(1, appointmentId);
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
            ps.setDate(4, java.sql.Date.valueOf(workDate));
            ps.setTime(5, java.sql.Time.valueOf(end));
            ps.setTime(6, java.sql.Time.valueOf(start));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("kiểm tra trùng lịch", e);
        }
    }

    @Override
    public List<AppointmentServiceLine> findServices(int appointmentId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SERVICES)) {
            ps.setInt(1, appointmentId);
            List<AppointmentServiceLine> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AppointmentServiceLine l = new AppointmentServiceLine();
                    l.setServiceName(rs.getString("service_name"));
                    l.setUnitPrice(rs.getBigDecimal("unit_price"));
                    list.add(l);
                }
            }
            return list;
        } catch (SQLException e) {
            throw wrap("đọc dịch vụ của lịch hẹn", e);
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

    private AppointmentInfo map(ResultSet rs) throws SQLException {
        AppointmentInfo i = new AppointmentInfo();
        i.setAppointmentId(rs.getInt("appointment_id"));
        i.setPatientId(rs.getInt("patient_id"));
        i.setScheduleId(rs.getInt("schedule_id"));
        i.setDoctorId(rs.getInt("doctor_id"));
        i.setDoctorName(rs.getString("doctor_name"));
        i.setSpecialtyName(rs.getString("specialty_name"));
        i.setWorkDate(getLocalDate(rs, "work_date"));
        i.setStartTime(getLocalTime(rs, "start_time"));
        i.setEndTime(getLocalTime(rs, "end_time"));
        try {
            i.setStatus(AppointmentStatus.fromDb(rs.getString("status")));
        } catch (IllegalArgumentException e) {
            throw new DataAccessException("Dữ liệu APPOINTMENT.status không hợp lệ: " + e.getMessage(), e);
        }
        i.setReason(rs.getString("reason"));
        i.setEstCost(rs.getBigDecimal("est_cost"));
        i.setNote(rs.getString("note"));
        return i;
    }
}

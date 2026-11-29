package com.clinic.main.BacSi.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.exception.DataAccessException;
import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.DungChung.model.Schedule;
import com.clinic.main.BacSi.dao.ScheduleDAO;
import com.clinic.main.BacSi.model.ScheduleSummary;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Cài đặt ScheduleDAO bằng JDBC + PreparedStatement.
 * Số lịch đã đặt của một ca = số APPOINTMENT có status khác "Đã hủy".
 */
public class ScheduleDAOImpl extends BaseDAO implements ScheduleDAO {

    private static final String SQL_BY_DOCTOR =
            "SELECT s.schedule_id, s.doctor_id, s.work_date, s.start_time, s.end_time, s.max_patients, "
                    + "(SELECT COUNT(*) FROM APPOINTMENT a WHERE a.schedule_id = s.schedule_id AND a.status <> ?) AS booked "
                    + "FROM SCHEDULE s WHERE s.doctor_id = ? AND s.work_date BETWEEN ? AND ? "
                    + "ORDER BY s.work_date, s.start_time";
    private static final String SQL_LOCK =
            "SELECT schedule_id, doctor_id, work_date, start_time, end_time, max_patients "
                    + "FROM SCHEDULE WITH (UPDLOCK, ROWLOCK) WHERE schedule_id = ? AND doctor_id = ?";
    private static final String SQL_OVERLAP =
            "SELECT TOP (1) 1 FROM SCHEDULE WHERE doctor_id = ? AND work_date = ? AND schedule_id <> ? "
                    + "AND start_time < ? AND end_time > ?";
    private static final String SQL_INSERT =
            "INSERT INTO SCHEDULE (doctor_id, work_date, start_time, end_time, max_patients) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE SCHEDULE SET work_date = ?, start_time = ?, end_time = ?, max_patients = ? "
                    + "WHERE schedule_id = ? AND doctor_id = ?";
    private static final String SQL_DELETE = "DELETE FROM SCHEDULE WHERE schedule_id = ? AND doctor_id = ?";

    @Override
    public List<ScheduleSummary> findByDoctor(int doctorId, LocalDate from, LocalDate to) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_DOCTOR)) {
            ps.setString(1, AppointmentStatus.CANCELLED.getDbValue());
            ps.setInt(2, doctorId);
            ps.setDate(3, Date.valueOf(from));
            ps.setDate(4, Date.valueOf(to));
            List<ScheduleSummary> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ScheduleSummary s = new ScheduleSummary();
                    s.setSchedule(mapSchedule(rs));
                    s.setBooked(rs.getInt("booked"));
                    list.add(s);
                }
            }
            return list;
        } catch (SQLException e) {
            throw wrap("đọc lịch làm việc", e);
        }
    }

    @Override
    public Schedule lockByDoctor(Connection conn, int doctorId, int scheduleId) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_LOCK)) {
            ps.setInt(1, scheduleId);
            ps.setInt(2, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSchedule(rs) : null;
            }
        } catch (SQLException e) {
            throw wrap("khóa ca làm việc", e);
        }
    }

    @Override
    public boolean existsOverlap(Connection conn, int doctorId, LocalDate workDate, LocalTime start, LocalTime end,
                                 int excludeScheduleId) {
        // Hai khoảng giờ giao nhau khi: bắt đầu_cũ < kết thúc_mới và kết thúc_cũ > bắt đầu_mới
        try (PreparedStatement ps = conn.prepareStatement(SQL_OVERLAP)) {
            ps.setInt(1, doctorId);
            ps.setDate(2, Date.valueOf(workDate));
            ps.setInt(3, excludeScheduleId);
            ps.setTime(4, Time.valueOf(end));
            ps.setTime(5, Time.valueOf(start));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("kiểm tra trùng ca làm việc", e);
        }
    }

    @Override
    public int insert(Connection conn, Schedule s) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getDoctorId());
            ps.setDate(2, Date.valueOf(s.getWorkDate()));
            ps.setTime(3, Time.valueOf(s.getStartTime()));
            ps.setTime(4, Time.valueOf(s.getEndTime()));
            ps.setInt(5, s.getMaxPatients());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new DataAccessException("Không lấy được schedule_id vừa tạo");
        } catch (SQLException e) {
            throw wrap("thêm ca làm việc", e);
        }
    }

    @Override
    public boolean update(Connection conn, Schedule s) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setDate(1, Date.valueOf(s.getWorkDate()));
            ps.setTime(2, Time.valueOf(s.getStartTime()));
            ps.setTime(3, Time.valueOf(s.getEndTime()));
            ps.setInt(4, s.getMaxPatients());
            ps.setInt(5, s.getScheduleId());
            ps.setInt(6, s.getDoctorId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("cập nhật ca làm việc", e);
        }
    }

    @Override
    public boolean delete(Connection conn, int doctorId, int scheduleId) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, scheduleId);
            ps.setInt(2, doctorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("xóa ca làm việc", e);
        }
    }

    private Schedule mapSchedule(ResultSet rs) throws SQLException {
        Schedule s = new Schedule();
        s.setScheduleId(rs.getInt("schedule_id"));
        s.setDoctorId(rs.getInt("doctor_id"));
        s.setWorkDate(getLocalDate(rs, "work_date"));
        s.setStartTime(getLocalTime(rs, "start_time"));
        s.setEndTime(getLocalTime(rs, "end_time"));
        s.setMaxPatients(rs.getInt("max_patients"));
        return s;
    }
}

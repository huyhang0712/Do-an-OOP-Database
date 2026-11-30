package com.clinic.main.BenhNhan.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.DungChung.model.Schedule;
import com.clinic.main.BenhNhan.dao.ScheduleDAO;
import com.clinic.main.BenhNhan.model.ScheduleSlot;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Cài đặt ScheduleDAO bằng JDBC + PreparedStatement.
 * Số lịch đã đặt của một ca = số APPOINTMENT có status khác "Đã hủy".
 */
public class ScheduleDAOImpl extends BaseDAO implements ScheduleDAO {

    private static final String SELECT =
            "SELECT s.schedule_id, s.doctor_id, s.work_date, s.start_time, s.end_time, s.max_patients, "
                    + "d.full_name AS doctor_name, d.consultation_fee, sp.name AS specialty_name, "
                    + "(SELECT COUNT(*) FROM APPOINTMENT a WHERE a.schedule_id = s.schedule_id AND a.status <> ?) AS booked "
                    + "FROM SCHEDULE s "
                    + "JOIN DOCTOR d ON d.doctor_id = s.doctor_id "
                    + "JOIN SPECIALTY sp ON sp.specialty_id = d.specialty_id "
                    + "LEFT JOIN [USER] du ON du.user_id = d.user_id "
                    + "WHERE d.is_active = 1 AND sp.is_active = 1 AND (d.user_id IS NULL OR du.is_active = 1)";

    private static final String SQL_LOCK =
            "SELECT schedule_id, doctor_id, work_date, start_time, end_time, max_patients "
                    + "FROM SCHEDULE WITH (UPDLOCK, ROWLOCK) WHERE schedule_id = ?";

    @Override
    public List<ScheduleSlot> findSlots(Integer doctorId, Integer specialtyId, LocalDate from, LocalDate to) {
        StringBuilder sql = new StringBuilder(SELECT);
        sql.append(" AND s.work_date BETWEEN ? AND ?");
        if (doctorId != null) {
            sql.append(" AND s.doctor_id = ?");
        }
        if (specialtyId != null) {
            sql.append(" AND d.specialty_id = ?");
        }
        sql.append(" ORDER BY s.work_date, s.start_time, d.full_name");
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setString(i++, AppointmentStatus.CANCELLED.getDbValue());
            ps.setDate(i++, Date.valueOf(from));
            ps.setDate(i++, Date.valueOf(to));
            if (doctorId != null) {
                ps.setInt(i++, doctorId);
            }
            if (specialtyId != null) {
                ps.setInt(i, specialtyId);
            }
            List<ScheduleSlot> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSlot(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw wrap("đọc lịch làm việc", e);
        }
    }

    @Override
    public ScheduleSlot findSlotById(int scheduleId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + " AND s.schedule_id = ?")) {
            ps.setString(1, AppointmentStatus.CANCELLED.getDbValue());
            ps.setInt(2, scheduleId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSlot(rs) : null;
            }
        } catch (SQLException e) {
            throw wrap("đọc ca khám", e);
        }
    }

    @Override
    public Schedule lockById(Connection conn, int scheduleId) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_LOCK)) {
            ps.setInt(1, scheduleId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSchedule(rs) : null;
            }
        } catch (SQLException e) {
            throw wrap("khóa ca khám", e);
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

    @Override
    public boolean isBookable(Connection conn, int scheduleId) {
        String sql = "SELECT 1 FROM SCHEDULE s JOIN DOCTOR d ON d.doctor_id = s.doctor_id "
                + "JOIN SPECIALTY sp ON sp.specialty_id = d.specialty_id LEFT JOIN [USER] du ON du.user_id = d.user_id "
                + "WHERE s.schedule_id = ? AND d.is_active = 1 AND sp.is_active = 1 "
                + "AND (d.user_id IS NULL OR du.is_active = 1)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, scheduleId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("kiểm tra bác sĩ của ca khám", e);
        }
    }

    private ScheduleSlot mapSlot(ResultSet rs) throws SQLException {
        ScheduleSlot slot = new ScheduleSlot();
        slot.setSchedule(mapSchedule(rs));
        slot.setDoctorName(rs.getString("doctor_name"));
        slot.setSpecialtyName(rs.getString("specialty_name"));
        slot.setConsultationFee(rs.getBigDecimal("consultation_fee"));
        slot.setBooked(rs.getInt("booked"));
        return slot;
    }
}

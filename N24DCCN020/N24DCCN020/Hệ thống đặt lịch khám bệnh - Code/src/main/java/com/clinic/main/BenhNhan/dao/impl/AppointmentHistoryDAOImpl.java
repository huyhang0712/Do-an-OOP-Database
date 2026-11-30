package com.clinic.main.BenhNhan.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.model.AppointmentHistory;
import com.clinic.main.BenhNhan.dao.AppointmentHistoryDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Cài đặt AppointmentHistoryDAO bằng JDBC + PreparedStatement.
 * changed_at do CSDL tự gán (DEFAULT CURRENT_TIMESTAMP) nên không đưa vào câu INSERT.
 */
public class AppointmentHistoryDAOImpl extends BaseDAO implements AppointmentHistoryDAO {

    private static final String SQL_INSERT =
            "INSERT INTO APPOINTMENT_HISTORY (appointment_id, changed_id, old_status, new_status, reason) "
                    + "VALUES (?, ?, ?, ?, ?)";

    @Override
    public void insert(Connection conn, AppointmentHistory h) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setInt(1, h.getAppointmentId());
            ps.setInt(2, h.getChangedId());
            setNullableString(ps, 3, h.getOldStatus() == null ? null : h.getOldStatus().getDbValue());
            ps.setString(4, h.getNewStatus().getDbValue());
            setNullableString(ps, 5, h.getReason());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("lưu lịch sử thay đổi lịch hẹn", e);
        }
    }
}

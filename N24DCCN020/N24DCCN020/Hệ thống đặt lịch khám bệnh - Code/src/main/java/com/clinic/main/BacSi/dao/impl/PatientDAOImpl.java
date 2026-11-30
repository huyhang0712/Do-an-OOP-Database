package com.clinic.main.BacSi.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.main.BacSi.dao.PatientDAO;
import com.clinic.main.BacSi.model.PatientSummary;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Cài đặt PatientDAO (phía bác sĩ) bằng JDBC + PreparedStatement.
 * Bệnh nhân chỉ hiện ra khi đã có ít nhất một lịch hẹn thuộc ca của bác sĩ.
 */
public class PatientDAOImpl extends BaseDAO implements PatientDAO {

    private static final String SELECT =
            "SELECT DISTINCT p.patient_id, p.full_name, u.phone, u.email, p.dob, p.gender, p.address "
                    + "FROM PATIENT p "
                    + "JOIN APPOINTMENT a ON a.patient_id = p.patient_id "
                    + "JOIN SCHEDULE s ON s.schedule_id = a.schedule_id "
                    + "LEFT JOIN [USER] u ON u.user_id = p.user_id "
                    + "WHERE s.doctor_id = ?";

    @Override
    public List<PatientSummary> findByDoctor(int doctorId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + " ORDER BY p.full_name, p.patient_id")) {
            ps.setInt(1, doctorId);
            List<PatientSummary> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw wrap("đọc danh sách bệnh nhân", e);
        }
    }

    @Override
    public PatientSummary findByDoctorAndId(int doctorId, int patientId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + " AND p.patient_id = ?")) {
            ps.setInt(1, doctorId);
            ps.setInt(2, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw wrap("đọc hồ sơ bệnh nhân", e);
        }
    }

    private PatientSummary map(ResultSet rs) throws SQLException {
        PatientSummary p = new PatientSummary();
        p.setPatientId(rs.getInt("patient_id"));
        p.setFullName(rs.getString("full_name"));
        p.setPhone(rs.getString("phone"));
        p.setEmail(rs.getString("email"));
        p.setDob(getLocalDate(rs, "dob"));
        p.setGender(rs.getString("gender"));
        p.setAddress(rs.getString("address"));
        return p;
    }
}

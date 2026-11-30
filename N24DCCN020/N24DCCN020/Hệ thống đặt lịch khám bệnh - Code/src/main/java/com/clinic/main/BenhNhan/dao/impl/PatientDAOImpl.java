package com.clinic.main.BenhNhan.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.exception.DataAccessException;
import com.clinic.DungChung.model.Patient;
import com.clinic.main.BenhNhan.dao.PatientDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Cài đặt PatientDAO bằng JDBC + PreparedStatement.
 */
public class PatientDAOImpl extends BaseDAO implements PatientDAO {

    private static final String SQL_FIND_BY_USER =
            "SELECT patient_id, user_id, full_name, dob, gender, address FROM PATIENT WHERE user_id = ?";
    private static final String SQL_INSERT =
            "INSERT INTO PATIENT (user_id, full_name, dob, gender, address) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE PATIENT SET full_name = ?, dob = ?, gender = ?, address = ? WHERE patient_id = ?";

    @Override
    public Patient findByUserId(int userId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_USER)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Patient p = new Patient();
                p.setPatientId(rs.getInt("patient_id"));
                p.setUserId(getInteger(rs, "user_id"));
                p.setFullName(rs.getString("full_name"));
                p.setDob(getLocalDate(rs, "dob"));
                p.setGender(rs.getString("gender"));
                p.setAddress(rs.getString("address"));
                return p;
            }
        } catch (SQLException e) {
            throw wrap("tìm hồ sơ bệnh nhân", e);
        }
    }

    @Override
    public int insert(Connection conn, Patient patient) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            setNullableInt(ps, 1, patient.getUserId());
            ps.setString(2, patient.getFullName());
            setNullableDate(ps, 3, patient.getDob());
            setNullableString(ps, 4, patient.getGender());
            setNullableString(ps, 5, patient.getAddress());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new DataAccessException("Không lấy được patient_id vừa tạo");
        } catch (SQLException e) {
            throw wrap("thêm hồ sơ bệnh nhân", e);
        }
    }

    @Override
    public boolean update(Connection conn, Patient patient) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, patient.getFullName());
            setNullableDate(ps, 2, patient.getDob());
            setNullableString(ps, 3, patient.getGender());
            setNullableString(ps, 4, patient.getAddress());
            ps.setInt(5, patient.getPatientId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("cập nhật hồ sơ bệnh nhân", e);
        }
    }
}

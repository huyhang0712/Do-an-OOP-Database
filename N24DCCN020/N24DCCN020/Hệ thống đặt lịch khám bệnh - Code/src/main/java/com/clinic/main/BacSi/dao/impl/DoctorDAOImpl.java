package com.clinic.main.BacSi.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.model.Doctor;
import com.clinic.main.BacSi.dao.DoctorDAO;
import com.clinic.main.BacSi.model.DoctorProfile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Cài đặt DoctorDAO bằng JDBC + PreparedStatement.
 */
public class DoctorDAOImpl extends BaseDAO implements DoctorDAO {

    private static final String SQL_PROFILE =
            "SELECT TOP (1) d.doctor_id, d.user_id, d.specialty_id, d.full_name, d.dob, d.gender, d.address, "
                    + "d.qualification, d.experience, d.bio, d.avatar, d.is_active, sp.name AS specialty_name "
                    + "FROM DOCTOR d JOIN SPECIALTY sp ON sp.specialty_id = d.specialty_id "
                    + "WHERE d.user_id = ? AND d.is_active = 1 ORDER BY d.doctor_id";
    private static final String SQL_LOCK = "SELECT doctor_id FROM DOCTOR WITH (UPDLOCK, ROWLOCK) WHERE doctor_id = ?";
    private static final String SQL_UPDATE_PROFILE =
            "UPDATE DOCTOR SET full_name = ?, dob = ?, gender = ?, address = ? WHERE doctor_id = ? AND user_id = ?";

    @Override
    public DoctorProfile findProfileByUserId(int userId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_PROFILE)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Doctor d = new Doctor();
                d.setDoctorId(rs.getInt("doctor_id"));
                d.setUserId(getInteger(rs, "user_id"));
                d.setSpecialtyId(rs.getInt("specialty_id"));
                d.setFullName(rs.getString("full_name"));
                d.setDob(getLocalDate(rs, "dob"));
                d.setGender(rs.getString("gender"));
                d.setAddress(rs.getString("address"));
                d.setQualification(rs.getString("qualification"));
                d.setExperience(getInteger(rs, "experience"));
                d.setBio(rs.getString("bio"));
                d.setAvatar(rs.getString("avatar"));
                d.setActive(rs.getBoolean("is_active"));
                DoctorProfile profile = new DoctorProfile();
                profile.setDoctor(d);
                profile.setSpecialtyName(rs.getString("specialty_name"));
                return profile;
            }
        } catch (SQLException e) {
            throw wrap("tìm hồ sơ bác sĩ", e);
        }
    }

    @Override
    public boolean lockById(Connection conn, int doctorId) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_LOCK)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("khóa hồ sơ bác sĩ", e);
        }
    }

    @Override
    public boolean updateProfile(Connection conn, Doctor doctor) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_PROFILE)) {
            ps.setString(1, doctor.getFullName());
            setNullableDate(ps, 2, doctor.getDob());
            setNullableString(ps, 3, doctor.getGender());
            setNullableString(ps, 4, doctor.getAddress());
            ps.setInt(5, doctor.getDoctorId());
            setNullableInt(ps, 6, doctor.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("cập nhật hồ sơ bác sĩ", e);
        }
    }
}

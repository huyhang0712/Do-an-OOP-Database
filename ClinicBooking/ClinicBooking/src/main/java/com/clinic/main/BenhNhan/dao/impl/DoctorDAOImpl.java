package com.clinic.main.BenhNhan.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.model.Doctor;
import com.clinic.main.BenhNhan.dao.DoctorDAO;
import com.clinic.main.BenhNhan.model.DoctorInfo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Cài đặt DoctorDAO bằng JDBC + PreparedStatement.
 * Phí khám đọc từ cột DOCTOR.consultation_fee (cột này chưa có trong model Doctor nên đọc vào DoctorInfo).
 */
public class DoctorDAOImpl extends BaseDAO implements DoctorDAO {

    private static final String SELECT =
            "SELECT d.doctor_id, d.user_id, d.specialty_id, d.full_name, d.dob, d.gender, d.address, "
                    + "d.qualification, d.experience, d.bio, d.avatar, d.is_active, d.consultation_fee, "
                    + "sp.name AS specialty_name "
                    + "FROM DOCTOR d JOIN SPECIALTY sp ON sp.specialty_id = d.specialty_id "
                    + "LEFT JOIN [USER] du ON du.user_id = d.user_id "
                    + "WHERE d.is_active = 1 AND sp.is_active = 1 AND (d.user_id IS NULL OR du.is_active = 1)";

    @Override
    public List<DoctorInfo> search(Integer specialtyId, String keyword) {
        StringBuilder sql = new StringBuilder(SELECT);
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        if (specialtyId != null) {
            sql.append(" AND d.specialty_id = ?");
        }
        if (hasKeyword) {
            sql.append(" AND d.full_name LIKE ?");
        }
        sql.append(" ORDER BY d.full_name");
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int i = 1;
            if (specialtyId != null) {
                ps.setInt(i++, specialtyId);
            }
            if (hasKeyword) {
                ps.setString(i, "%" + keyword.trim() + "%");
            }
            List<DoctorInfo> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw wrap("tìm bác sĩ", e);
        }
    }

    @Override
    public DoctorInfo findInfoById(int doctorId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + " AND d.doctor_id = ?")) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw wrap("tìm bác sĩ theo mã", e);
        }
    }

    private DoctorInfo map(ResultSet rs) throws SQLException {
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
        DoctorInfo info = new DoctorInfo();
        info.setDoctor(d);
        info.setSpecialtyName(rs.getString("specialty_name"));
        info.setConsultationFee(rs.getBigDecimal("consultation_fee"));
        return info;
    }
}

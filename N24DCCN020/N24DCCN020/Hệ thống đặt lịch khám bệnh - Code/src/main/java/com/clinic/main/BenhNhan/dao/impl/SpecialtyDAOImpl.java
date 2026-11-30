package com.clinic.main.BenhNhan.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.model.Specialty;
import com.clinic.main.BenhNhan.dao.SpecialtyDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Cài đặt SpecialtyDAO bằng JDBC + PreparedStatement.
 */
public class SpecialtyDAOImpl extends BaseDAO implements SpecialtyDAO {

    private static final String SQL_ACTIVE =
            "SELECT specialty_id, name, description, is_active FROM SPECIALTY WHERE is_active = 1 ORDER BY name";

    @Override
    public List<Specialty> findAllActive() {
        List<Specialty> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTIVE);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Specialty s = new Specialty();
                s.setSpecialtyId(rs.getInt("specialty_id"));
                s.setName(rs.getString("name"));
                s.setDescription(rs.getString("description"));
                s.setActive(rs.getBoolean("is_active"));
                list.add(s);
            }
            return list;
        } catch (SQLException e) {
            throw wrap("đọc danh sách chuyên khoa", e);
        }
    }
}

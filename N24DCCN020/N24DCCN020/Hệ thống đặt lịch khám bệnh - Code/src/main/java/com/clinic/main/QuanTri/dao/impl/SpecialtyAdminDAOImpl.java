package com.clinic.main.QuanTri.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.model.Specialty;
import com.clinic.main.QuanTri.dao.SpecialtyAdminDAO;
import com.clinic.main.QuanTri.model.SpecialtyRow;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SpecialtyAdminDAOImpl extends BaseDAO implements SpecialtyAdminDAO {
    private static final String SQL_SEARCH =
            "SELECT s.specialty_id, s.name, s.description, s.is_active, "
            + "(SELECT COUNT(*) FROM DOCTOR d WHERE d.specialty_id = s.specialty_id AND d.is_active = 1) AS doctors "
            + "FROM SPECIALTY s WHERE (s.name LIKE ? OR s.description LIKE ?) ORDER BY s.name";

    @Override
    public List<SpecialtyRow> search(String keyword) {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<SpecialtyRow> list = new ArrayList<>();
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_SEARCH)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new SpecialtyRow(map(rs), rs.getInt("doctors")));
                }
            }
            return list;
        } catch (SQLException e) {
            throw wrap("đọc danh sách chuyên khoa", e);
        }
    }

    @Override
    public Specialty findById(int id) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT specialty_id, name, description, is_active FROM SPECIALTY WHERE specialty_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw wrap("đọc chuyên khoa", e);
        }
    }

    @Override
    public boolean existsByName(String name, int excludeId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT 1 FROM SPECIALTY WHERE LOWER(name) = LOWER(?) AND specialty_id <> ?")) {
            ps.setString(1, name);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("kiểm tra trùng tên chuyên khoa", e);
        }
    }

    @Override
    public int insert(Connection conn, String name, String description) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO SPECIALTY (name, description, is_active) VALUES (?, ?, 1)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            setNullableString(ps, 2, description);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw wrap("thêm chuyên khoa", e);
        }
    }

    @Override
    public boolean update(Connection conn, int id, String name, String description) {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE SPECIALTY SET name = ?, description = ? WHERE specialty_id = ?")) {
            ps.setString(1, name);
            setNullableString(ps, 2, description);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("cập nhật chuyên khoa", e);
        }
    }

    @Override
    public boolean setActive(Connection conn, int id, boolean active) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE SPECIALTY SET is_active = ? WHERE specialty_id = ?")) {
            ps.setBoolean(1, active);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("đổi trạng thái chuyên khoa", e);
        }
    }

    @Override
    public boolean isActive(Connection conn, int id) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM SPECIALTY WITH (UPDLOCK, ROWLOCK) WHERE specialty_id = ? AND is_active = 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("kiểm tra chuyên khoa", e);
        }
    }

    private Specialty map(ResultSet rs) throws SQLException {
        Specialty s = new Specialty();
        s.setSpecialtyId(rs.getInt("specialty_id"));
        s.setName(rs.getString("name"));
        s.setDescription(rs.getString("description"));
        s.setActive(rs.getBoolean("is_active"));
        return s;
    }
}

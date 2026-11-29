package com.clinic.main.QuanTri.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.model.Service;
import com.clinic.main.QuanTri.dao.ServiceAdminDAO;
import com.clinic.main.QuanTri.model.ServiceRow;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ServiceAdminDAOImpl extends BaseDAO implements ServiceAdminDAO {
    @Override
    public List<ServiceRow> search(String keyword) {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT s.service_id, s.name, s.description, s.price, s.is_active, "
                + "(SELECT COUNT(*) FROM APPOINTMENT_SERVICE x WHERE x.service_id = s.service_id) AS used "
                + "FROM SERVICE s WHERE (s.name LIKE ? OR s.description LIKE ?) ORDER BY s.name";
        List<ServiceRow> list = new ArrayList<>();
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ServiceRow(map(rs), rs.getInt("used")));
                }
            }
            return list;
        } catch (SQLException e) {
            throw wrap("đọc danh sách dịch vụ", e);
        }
    }

    @Override
    public Service findById(int id) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT service_id, name, description, price, is_active FROM SERVICE WHERE service_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw wrap("đọc dịch vụ", e);
        }
    }

    @Override
    public boolean existsByName(String name, int excludeId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT 1 FROM SERVICE WHERE LOWER(name) = LOWER(?) AND service_id <> ?")) {
            ps.setString(1, name);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("kiểm tra trùng tên dịch vụ", e);
        }
    }

    @Override
    public int insert(Connection conn, String name, String description, BigDecimal price) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO SERVICE (name, description, price, is_active) VALUES (?, ?, ?, 1)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            setNullableString(ps, 2, description);
            ps.setBigDecimal(3, price);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw wrap("thêm dịch vụ", e);
        }
    }

    @Override
    public boolean update(Connection conn, int id, String name, String description, BigDecimal price) {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE SERVICE SET name = ?, description = ?, price = ? WHERE service_id = ?")) {
            ps.setString(1, name);
            setNullableString(ps, 2, description);
            ps.setBigDecimal(3, price);
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("cập nhật dịch vụ", e);
        }
    }

    @Override
    public boolean setActive(Connection conn, int id, boolean active) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE SERVICE SET is_active = ? WHERE service_id = ?")) {
            ps.setBoolean(1, active);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("đổi trạng thái dịch vụ", e);
        }
    }

    private Service map(ResultSet rs) throws SQLException {
        Service s = new Service();
        s.setServiceId(rs.getInt("service_id"));
        s.setName(rs.getString("name"));
        s.setDescription(rs.getString("description"));
        s.setPrice(rs.getBigDecimal("price"));
        s.setActive(rs.getBoolean("is_active"));
        return s;
    }
}

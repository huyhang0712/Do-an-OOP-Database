package com.clinic.main.QuanTri.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.model.Medicine;
import com.clinic.main.QuanTri.dao.MedicineAdminDAO;
import com.clinic.main.QuanTri.model.MedicineRow;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MedicineAdminDAOImpl extends BaseDAO implements MedicineAdminDAO {
    private static final String COLS = "medicine_id, name, active_ing, unit, price, instruction, is_active";

    @Override
    public List<MedicineRow> search(String keyword) {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT m.medicine_id, m.name, m.active_ing, m.unit, m.price, m.instruction, m.is_active, "
                + "(SELECT COUNT(*) FROM PRESCRIPTION_DETAIL d WHERE d.medicine_id = m.medicine_id) AS used "
                + "FROM MEDICINE m WHERE (m.name LIKE ? OR m.active_ing LIKE ?) ORDER BY m.name";
        List<MedicineRow> list = new ArrayList<>();
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new MedicineRow(map(rs), rs.getInt("used")));
                }
            }
            return list;
        } catch (SQLException e) {
            throw wrap("đọc danh mục thuốc", e);
        }
    }

    @Override
    public Medicine findById(int id) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT " + COLS + " FROM MEDICINE WHERE medicine_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw wrap("đọc thuốc", e);
        }
    }

    @Override
    public boolean existsByNameAndUnit(String name, String unit, int excludeId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT 1 FROM MEDICINE WHERE LOWER(name) = LOWER(?) AND LOWER(COALESCE(unit, '')) = LOWER(?) "
                     + "AND medicine_id <> ?")) {
            ps.setString(1, name);
            ps.setString(2, unit == null ? "" : unit);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("kiểm tra trùng thuốc", e);
        }
    }

    @Override
    public int insert(Connection conn, Medicine m) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO MEDICINE (name, active_ing, unit, price, instruction, is_active) VALUES (?, ?, ?, ?, ?, 1)",
                Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, m);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw wrap("thêm thuốc", e);
        }
    }

    @Override
    public boolean update(Connection conn, Medicine m) {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE MEDICINE SET name = ?, active_ing = ?, unit = ?, price = ?, instruction = ? WHERE medicine_id = ?")) {
            bind(ps, m);
            ps.setInt(6, m.getMedicineId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("cập nhật thuốc", e);
        }
    }

    @Override
    public boolean setActive(Connection conn, int id, boolean active) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE MEDICINE SET is_active = ? WHERE medicine_id = ?")) {
            ps.setBoolean(1, active);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("đổi trạng thái thuốc", e);
        }
    }

    private void bind(PreparedStatement ps, Medicine m) throws SQLException {
        ps.setString(1, m.getName());
        setNullableString(ps, 2, m.getActiveIng());
        setNullableString(ps, 3, m.getUnit());
        ps.setBigDecimal(4, m.getPrice());
        setNullableString(ps, 5, m.getInstruction());
    }

    private Medicine map(ResultSet rs) throws SQLException {
        Medicine m = new Medicine();
        m.setMedicineId(rs.getInt("medicine_id"));
        m.setName(rs.getString("name"));
        m.setActiveIng(rs.getString("active_ing"));
        m.setUnit(rs.getString("unit"));
        m.setPrice(rs.getBigDecimal("price"));
        m.setInstruction(rs.getString("instruction"));
        m.setActive(rs.getBoolean("is_active"));
        return m;
    }
}

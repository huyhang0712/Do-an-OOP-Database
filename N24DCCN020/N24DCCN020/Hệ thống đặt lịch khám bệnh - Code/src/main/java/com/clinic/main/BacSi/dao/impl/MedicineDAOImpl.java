package com.clinic.main.BacSi.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.model.Medicine;
import com.clinic.main.BacSi.dao.MedicineDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Cài đặt MedicineDAO bằng JDBC + PreparedStatement.
 */
public class MedicineDAOImpl extends BaseDAO implements MedicineDAO {

    private static final String SQL_SEARCH =
            "SELECT TOP (100) medicine_id, name, active_ing, unit, price, instruction, is_active FROM MEDICINE "
                    + "WHERE is_active = 1 AND (name LIKE ? OR active_ing LIKE ?) ORDER BY name";
    private static final String SQL_EXISTS_ACTIVE =
            "SELECT 1 FROM MEDICINE WITH (UPDLOCK, ROWLOCK) WHERE medicine_id = ? AND is_active = 1";

    @Override
    public List<Medicine> search(String keyword) {
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SEARCH)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            List<Medicine> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Medicine m = new Medicine();
                    m.setMedicineId(rs.getInt("medicine_id"));
                    m.setName(rs.getString("name"));
                    m.setActiveIng(rs.getString("active_ing"));
                    m.setUnit(rs.getString("unit"));
                    m.setPrice(rs.getBigDecimal("price"));
                    m.setInstruction(rs.getString("instruction"));
                    m.setActive(rs.getBoolean("is_active"));
                    list.add(m);
                }
            }
            return list;
        } catch (SQLException e) {
            throw wrap("tra cứu thuốc", e);
        }
    }

    @Override
    public boolean existsActive(Connection conn, int medicineId) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_EXISTS_ACTIVE)) {
            ps.setInt(1, medicineId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("kiểm tra thuốc trong danh mục", e);
        }
    }
}

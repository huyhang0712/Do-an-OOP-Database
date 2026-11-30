package com.clinic.main.BenhNhan.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.model.Service;
import com.clinic.main.BenhNhan.dao.ServiceDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Cài đặt ServiceDAO bằng JDBC + PreparedStatement.
 */
public class ServiceDAOImpl extends BaseDAO implements ServiceDAO {

    private static final String SELECT =
            "SELECT service_id, name, description, price, is_active FROM SERVICE WHERE is_active = 1";

    @Override
    public List<Service> findAllActive() {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + " ORDER BY name");
             ResultSet rs = ps.executeQuery()) {
            return mapAll(rs);
        } catch (SQLException e) {
            throw wrap("đọc danh sách dịch vụ", e);
        }
    }

    @Override
    public List<Service> findActiveByIds(Collection<Integer> serviceIds) {
        if (serviceIds == null || serviceIds.isEmpty()) {
            return new ArrayList<>();
        }
        StringBuilder in = new StringBuilder();
        for (int i = 0; i < serviceIds.size(); i++) {
            in.append(i == 0 ? "?" : ", ?");
        }
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + " AND service_id IN (" + in + ") ORDER BY name")) {
            int i = 1;
            for (Integer id : serviceIds) {
                ps.setInt(i++, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return mapAll(rs);
            }
        } catch (SQLException e) {
            throw wrap("đọc dịch vụ theo mã", e);
        }
    }

    private List<Service> mapAll(ResultSet rs) throws SQLException {
        List<Service> list = new ArrayList<>();
        while (rs.next()) {
            Service s = new Service();
            s.setServiceId(rs.getInt("service_id"));
            s.setName(rs.getString("name"));
            s.setDescription(rs.getString("description"));
            s.setPrice(rs.getBigDecimal("price"));
            s.setActive(rs.getBoolean("is_active"));
            list.add(s);
        }
        return list;
    }
}

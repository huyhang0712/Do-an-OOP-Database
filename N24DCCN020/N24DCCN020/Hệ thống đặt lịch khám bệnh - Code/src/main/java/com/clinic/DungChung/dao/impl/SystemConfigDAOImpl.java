package com.clinic.DungChung.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.dao.SystemConfigDAO;
import com.clinic.DungChung.model.SystemConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Cài đặt SystemConfigDAO bằng JDBC + PreparedStatement.
 */
public class SystemConfigDAOImpl extends BaseDAO implements SystemConfigDAO {

    private static final String COLUMNS = "config_id, config_key, config_value, description";
    private static final String SQL_FIND_ALL = "SELECT " + COLUMNS + " FROM SYSTEM_CONFIG ORDER BY config_key";
    private static final String SQL_FIND_BY_KEY = "SELECT " + COLUMNS + " FROM SYSTEM_CONFIG WHERE config_key = ?";
    private static final String SQL_UPDATE_VALUE = "UPDATE SYSTEM_CONFIG SET config_value = ? WHERE config_key = ?";

    @Override
    public List<SystemConfig> findAll() {
        List<SystemConfig> result = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw wrap("đọc cấu hình hệ thống", e);
        }
    }

    @Override
    public SystemConfig findByKey(String configKey) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_KEY)) {
            ps.setString(1, configKey);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw wrap("đọc cấu hình " + configKey, e);
        }
    }

    @Override
    public boolean updateValue(String configKey, String configValue) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_VALUE)) {
            setNullableString(ps, 1, configValue);
            ps.setString(2, configKey);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("cập nhật cấu hình " + configKey, e);
        }
    }

    private SystemConfig mapRow(ResultSet rs) throws SQLException {
        SystemConfig c = new SystemConfig();
        c.setConfigId(rs.getInt("config_id"));
        c.setConfigKey(rs.getString("config_key"));
        c.setConfigValue(rs.getString("config_value"));
        c.setDescription(rs.getString("description"));
        return c;
    }

    @Override
    public void upsert(java.sql.Connection conn, String key, String value) {
        // T-SQL không có ON DUPLICATE KEY: cập nhật trước, nếu chưa có khóa thì thêm mới (trong cùng transaction)
        try (java.sql.PreparedStatement ps = conn.prepareStatement(
                "UPDATE SYSTEM_CONFIG SET config_value = ? WHERE config_key = ?; "
                + "IF @@ROWCOUNT = 0 INSERT INTO SYSTEM_CONFIG (config_key, config_value) VALUES (?, ?)")) {
            ps.setString(1, value);
            ps.setString(2, key);
            ps.setString(3, key);
            ps.setString(4, value);
            ps.executeUpdate();
        } catch (java.sql.SQLException e) {
            throw wrap("lưu cấu hình " + key, e);
        }
    }

    @Override
    public int countFutureSchedulesOutside(java.time.LocalTime open, java.time.LocalTime close) {
        try (java.sql.Connection conn = getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) FROM SCHEDULE WHERE work_date >= CAST(GETDATE() AS date) "
                     + "AND (start_time < ? OR end_time > ?)")) {
            ps.setTime(1, java.sql.Time.valueOf(open));
            ps.setTime(2, java.sql.Time.valueOf(close));
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (java.sql.SQLException e) {
            throw wrap("kiểm tra ca làm việc theo giờ mở cửa", e);
        }
    }
}

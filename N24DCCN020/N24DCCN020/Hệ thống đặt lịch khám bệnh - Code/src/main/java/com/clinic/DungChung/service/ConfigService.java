package com.clinic.DungChung.service;

import com.clinic.DungChung.dao.SystemConfigDAO;
import com.clinic.DungChung.dao.impl.SystemConfigDAOImpl;
import com.clinic.DungChung.model.SystemConfig;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Logger;

/**
 * Đọc cấu hình hệ thống từ SYSTEM_CONFIG. Luôn đọc từ CSDL để thay đổi của admin có hiệu lực ngay.
 * Giá trị mặc định chỉ là phương án dự phòng khi khóa chưa có hoặc sai định dạng.
 */
public class ConfigService {

    private static final Logger LOG = Logger.getLogger(ConfigService.class.getName());

    private final SystemConfigDAO configDAO;

    public ConfigService() {
        this(new SystemConfigDAOImpl());
    }

    public ConfigService(SystemConfigDAO configDAO) {
        this.configDAO = configDAO;
    }

    public List<SystemConfig> getAll() {
        return configDAO.findAll();
    }

    public String getString(String key, String defaultValue) {
        SystemConfig config = configDAO.findByKey(key);
        if (config == null || config.getConfigValue() == null || config.getConfigValue().trim().isEmpty()) {
            LOG.warning("Thiếu cấu hình '" + key + "', dùng giá trị mặc định: " + defaultValue);
            return defaultValue;
        }
        return config.getConfigValue().trim();
    }

    public int getInt(String key, int defaultValue) {
        String value = getString(key, String.valueOf(defaultValue));
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            LOG.warning("Cấu hình '" + key + "' không phải số nguyên: " + value);
            return defaultValue;
        }
    }

    public LocalTime getTime(String key, LocalTime defaultValue) {
        String value = getString(key, defaultValue.toString());
        try {
            return LocalTime.parse(value);
        } catch (DateTimeParseException e) {
            LOG.warning("Cấu hình '" + key + "' không đúng định dạng hh:mm: " + value);
            return defaultValue;
        }
    }

    /** Ghi một giá trị cấu hình (khóa phải tồn tại trong SYSTEM_CONFIG). Có hiệu lực ngay vì các service đọc trực tiếp từ CSDL. */
    public boolean setValue(String key, String value) {
        return configDAO.updateValue(key, value);
    }
}

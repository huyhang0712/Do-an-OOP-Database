package com.clinic.DungChung.dao;

import com.clinic.DungChung.model.SystemConfig;

import java.util.List;

/**
 * Truy cập bảng SYSTEM_CONFIG.
 */
public interface SystemConfigDAO {

    List<SystemConfig> findAll();

    /** Tìm theo config_key; trả null nếu không có. */
    SystemConfig findByKey(String configKey);

    /** Cập nhật config_value theo config_key. Trả true nếu có dòng bị ảnh hưởng. */
    boolean updateValue(String configKey, String configValue);

    /** Ghi giá trị cấu hình trong transaction; tạo mới khóa nếu CSDL cũ chưa có. */
    void upsert(java.sql.Connection conn, String key, String value);

    /** Số ca làm việc từ hôm nay trở đi nằm ngoài khung giờ [open, close]. */
    int countFutureSchedulesOutside(java.time.LocalTime open, java.time.LocalTime close);
}

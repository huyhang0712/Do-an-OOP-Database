package com.clinic.DungChung.service;

/**
 * Các khóa cấu hình trong SYSTEM_CONFIG (theo báo cáo, mục Thiết kế xử lý - Quy ước chung).
 */
public final class ConfigKeys {

    public static final String CANCEL_MIN_HOURS = "cancel_min_hours";
    public static final String RESCHEDULE_MIN_HOURS = "reschedule_min_hours";
    public static final String WORK_OPEN_TIME = "work_open_time";
    public static final String WORK_CLOSE_TIME = "work_close_time";
    public static final String MIN_SLOT_MINUTES = "min_slot_minutes";
    public static final String SCHEDULE_MIN_ADVANCE_DAYS = "schedule_min_advance_days";
    public static final String PASSWORD_MIN_LENGTH = "password_min_length";

    public static final String MAX_PATIENTS_PER_SLOT = "max_patients_per_slot";

    private ConfigKeys() {
    }
}

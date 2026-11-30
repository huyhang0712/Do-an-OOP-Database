package com.clinic.DungChung.model;

/**
 * Vai trò người dùng, ứng với cột USER.role (admin, doctor, patient).
 */
public enum Role {
    ADMIN("admin", "Quản trị viên"),
    DOCTOR("doctor", "Bác sĩ"),
    PATIENT("patient", "Bệnh nhân");

    private final String dbValue;
    private final String displayName;

    Role(String dbValue, String displayName) {
        this.dbValue = dbValue;
        this.displayName = displayName;
    }

    /** Giá trị lưu trong CSDL. */
    public String getDbValue() {
        return dbValue;
    }

    /** Tên hiển thị trên giao diện. */
    public String getDisplayName() {
        return displayName;
    }

    /** Chuyển giá trị CSDL thành Role (không phân biệt hoa thường). */
    public static Role fromDb(String value) {
        if (value != null) {
            for (Role r : values()) {
                if (r.dbValue.equalsIgnoreCase(value.trim())) {
                    return r;
                }
            }
        }
        throw new IllegalArgumentException("Vai trò không hợp lệ: " + value);
    }
}

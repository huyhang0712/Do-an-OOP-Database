package com.clinic.DungChung.model;

/**
 * Trạng thái lịch hẹn, ứng với cột APPOINTMENT.status (lưu theo giá trị tiếng Việt).
 * Luồng chuyển trạng thái hợp lệ: Đã xác nhận → Đang khám | Đã hủy; Đang khám → Hoàn thành.
 */
public enum AppointmentStatus {
    CONFIRMED("Đã xác nhận"),
    IN_PROGRESS("Đang khám"),
    COMPLETED("Hoàn thành"),
    CANCELLED("Đã hủy");

    private final String dbValue;

    AppointmentStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    /** Giá trị lưu trong CSDL (đồng thời là tên hiển thị trên giao diện). */
    public String getDbValue() {
        return dbValue;
    }

    /** Chuyển giá trị CSDL thành AppointmentStatus. */
    public static AppointmentStatus fromDb(String value) {
        if (value != null) {
            for (AppointmentStatus s : values()) {
                if (s.dbValue.equals(value.trim())) {
                    return s;
                }
            }
        }
        throw new IllegalArgumentException("Trạng thái lịch hẹn không hợp lệ: " + value);
    }

    /** Kiểm tra việc chuyển từ trạng thái hiện tại sang trạng thái mới có hợp lệ không. */
    public boolean canTransitionTo(AppointmentStatus next) {
        if (next == null) {
            return false;
        }
        switch (this) {
            case CONFIRMED:
                return next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS:
                return next == COMPLETED;
            default:
                return false;
        }
    }

    @Override
    public String toString() {
        return dbValue;
    }
}

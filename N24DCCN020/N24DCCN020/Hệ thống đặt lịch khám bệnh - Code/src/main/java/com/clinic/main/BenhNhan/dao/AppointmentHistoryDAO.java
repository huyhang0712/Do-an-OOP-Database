package com.clinic.main.BenhNhan.dao;

import com.clinic.DungChung.model.AppointmentHistory;

import java.sql.Connection;

/**
 * Truy cập bảng APPOINTMENT_HISTORY (lịch sử thay đổi lịch hẹn).
 */
public interface AppointmentHistoryDAO {

    void insert(Connection conn, AppointmentHistory history);
}

package com.clinic.main.BacSi.dao;

import com.clinic.DungChung.model.AppointmentHistory;

import java.sql.Connection;

/**
 * Truy cập bảng APPOINTMENT_HISTORY (lịch sử thay đổi lịch hẹn) khi bác sĩ khám, hủy hoặc dời lịch.
 */
public interface AppointmentHistoryDAO {

    void insert(Connection conn, AppointmentHistory history);
}

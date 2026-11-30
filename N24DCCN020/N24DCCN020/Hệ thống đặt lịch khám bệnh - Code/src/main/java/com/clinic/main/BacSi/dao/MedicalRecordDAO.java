package com.clinic.main.BacSi.dao;

import com.clinic.DungChung.model.MedicalRecord;

import java.sql.Connection;

/**
 * Truy cập bảng MEDICAL_RECORD (phiếu khám). Mỗi lịch hẹn có tối đa một phiếu khám.
 */
public interface MedicalRecordDAO {

    /** Phiếu khám của lịch hẹn; trả null nếu chưa có. */
    MedicalRecord findByAppointment(int appointmentId);

    /** Phiếu khám của lịch hẹn, đọc trong transaction của conn; trả null nếu chưa có. */
    MedicalRecord findByAppointment(Connection conn, int appointmentId);

    /** Thêm phiếu khám trong transaction của conn; trả về record_id vừa sinh. */
    int insert(Connection conn, MedicalRecord record);

    /** Cập nhật nội dung phiếu khám của lịch hẹn. */
    boolean update(Connection conn, MedicalRecord record);
}

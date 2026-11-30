package com.clinic.main.BenhNhan.dao;

import com.clinic.DungChung.model.Patient;

import java.sql.Connection;

/**
 * Truy cập bảng PATIENT.
 */
public interface PatientDAO {

    /** Tìm hồ sơ bệnh nhân theo tài khoản; trả null nếu chưa có. */
    Patient findByUserId(int userId);

    /** Thêm hồ sơ trong transaction của conn; trả về patient_id vừa sinh. */
    int insert(Connection conn, Patient patient);

    /** Cập nhật hồ sơ (họ tên, ngày sinh, giới tính, địa chỉ). */
    boolean update(Connection conn, Patient patient);
}

package com.clinic.main.BacSi.dao;

import com.clinic.DungChung.model.Doctor;
import com.clinic.main.BacSi.model.DoctorProfile;

import java.sql.Connection;

/**
 * Truy cập bảng DOCTOR (kèm SPECIALTY) cho chính bác sĩ đang đăng nhập.
 */
public interface DoctorDAO {

    /** Hồ sơ bác sĩ đang hoạt động của tài khoản; trả null nếu tài khoản chưa liên kết hồ sơ bác sĩ. */
    DoctorProfile findProfileByUserId(int userId);

    /** Khóa dòng bác sĩ (SELECT ... FOR UPDATE) để các thao tác ghi ca làm việc của cùng bác sĩ chạy tuần tự. */
    boolean lockById(Connection conn, int doctorId);

    /** Cập nhật họ tên, ngày sinh, giới tính, địa chỉ. Chuyên khoa, trình độ, kinh nghiệm do quản trị viên quản lý. */
    boolean updateProfile(Connection conn, Doctor doctor);
}

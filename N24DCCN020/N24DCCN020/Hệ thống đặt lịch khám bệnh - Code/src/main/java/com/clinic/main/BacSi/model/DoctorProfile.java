package com.clinic.main.BacSi.model;

import com.clinic.DungChung.model.Doctor;

/**
 * Hồ sơ bác sĩ kèm tên chuyên khoa (kết quả JOIN DOCTOR - SPECIALTY). Dùng cho màn hình thông tin cá nhân.
 */
public class DoctorProfile {

    private Doctor doctor;
    private String specialtyName;

    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }

    public String getSpecialtyName() { return specialtyName; }
    public void setSpecialtyName(String specialtyName) { this.specialtyName = specialtyName; }

}

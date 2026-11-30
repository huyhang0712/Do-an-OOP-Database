package com.clinic.main.QuanTri.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Hồ sơ bác sĩ kèm thông tin tài khoản và chuyên khoa, dùng cho màn hình quản lý bác sĩ. */
public class DoctorRow {
    public int doctorId;
    public Integer userId;
    public int specialtyId;
    public String specialtyName;
    public String fullName;
    public String email;
    public String phone;
    public LocalDate dob;
    public String gender;
    public String address;
    public String qualification;
    public Integer experience;
    public String bio;
    public BigDecimal consultationFee;
    public boolean doctorActive;
    public Boolean accountActive;
}

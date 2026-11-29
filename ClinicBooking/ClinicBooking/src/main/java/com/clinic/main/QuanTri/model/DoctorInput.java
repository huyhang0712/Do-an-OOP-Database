package com.clinic.main.QuanTri.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Dữ liệu nhập từ form tạo/sửa bác sĩ. */
public class DoctorInput {
    public String fullName;
    public String email;
    public String phone;
    /** Để trống thì hệ thống sinh mật khẩu ngẫu nhiên (theo báo cáo: mật khẩu mặc định ngẫu nhiên). */
    public String password;
    public Integer specialtyId;
    public LocalDate dob;
    public String gender;
    public String address;
    public String qualification;
    public Integer experience;
    public String bio;
    public BigDecimal consultationFee;
}

package com.clinic.main.BenhNhan.model;

import com.clinic.DungChung.model.Doctor;

import java.math.BigDecimal;

/**
 * Bác sĩ kèm tên chuyên khoa và phí khám (kết quả JOIN DOCTOR - SPECIALTY). Dùng cho tra cứu và đặt lịch.
 */
public class DoctorInfo {

    private Doctor doctor;
    private String specialtyName;
    private BigDecimal consultationFee;

    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }

    public String getSpecialtyName() { return specialtyName; }
    public void setSpecialtyName(String specialtyName) { this.specialtyName = specialtyName; }

    public BigDecimal getConsultationFee() { return consultationFee; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; }

    @Override
    public String toString() {
        return doctor == null ? "" : doctor.getFullName();
    }

}

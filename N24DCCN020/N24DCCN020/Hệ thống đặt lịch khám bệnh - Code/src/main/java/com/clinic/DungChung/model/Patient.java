package com.clinic.DungChung.model;

import java.time.LocalDate;

/**
 * Model ánh xạ bảng PATIENT.
 */
public class Patient {

    /** Cột patient_id */
    private int patientId;
    /** Cột user_id */
    private Integer userId;
    /** Cột full_name */
    private String fullName;
    /** Cột dob */
    private LocalDate dob;
    /** Cột gender */
    private String gender;
    /** Cột address */
    private String address;

    public Patient() {
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return "Patient{" +
                "patientId=" + patientId +
                ", userId=" + userId +
                ", fullName='" + fullName + "'" +
                ", dob=" + dob +
                ", gender='" + gender + "'" +
                ", address='" + address + "'" +
                "}";
    }
}

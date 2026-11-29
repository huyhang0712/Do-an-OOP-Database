package com.clinic.DungChung.model;

import java.time.LocalDate;

/**
 * Model ánh xạ bảng DOCTOR.
 */
public class Doctor {

    /** Cột doctor_id */
    private int doctorId;
    /** Cột user_id */
    private Integer userId;
    /** Cột specialty_id */
    private int specialtyId;
    /** Cột full_name */
    private String fullName;
    /** Cột dob */
    private LocalDate dob;
    /** Cột gender */
    private String gender;
    /** Cột address */
    private String address;
    /** Cột qualification */
    private String qualification;
    /** Cột experience */
    private Integer experience;
    /** Cột bio */
    private String bio;
    /** Cột avatar */
    private String avatar;
    /** Cột is_active */
    private boolean active;

    public Doctor() {
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public int getSpecialtyId() {
        return specialtyId;
    }

    public void setSpecialtyId(int specialtyId) {
        this.specialtyId = specialtyId;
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

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public Integer getExperience() {
        return experience;
    }

    public void setExperience(Integer experience) {
        this.experience = experience;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Doctor{" +
                "doctorId=" + doctorId +
                ", userId=" + userId +
                ", specialtyId=" + specialtyId +
                ", fullName='" + fullName + "'" +
                ", dob=" + dob +
                ", gender='" + gender + "'" +
                ", address='" + address + "'" +
                ", qualification='" + qualification + "'" +
                ", experience=" + experience +
                ", bio='" + bio + "'" +
                ", avatar='" + avatar + "'" +
                ", active=" + active +
                "}";
    }
}

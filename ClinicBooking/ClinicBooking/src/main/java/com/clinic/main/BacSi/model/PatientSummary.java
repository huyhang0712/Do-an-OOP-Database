package com.clinic.main.BacSi.model;

import java.time.LocalDate;

/**
 * Thông tin bệnh nhân mà bác sĩ được phép xem (chỉ bệnh nhân đã có lịch hẹn với bác sĩ đó).
 */
public class PatientSummary {

    private int patientId;
    private String fullName;
    private String phone;
    private String email;
    private LocalDate dob;
    private String gender;
    private String address;

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

}

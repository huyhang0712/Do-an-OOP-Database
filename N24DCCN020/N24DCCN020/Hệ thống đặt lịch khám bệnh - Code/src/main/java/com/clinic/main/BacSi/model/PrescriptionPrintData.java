package com.clinic.main.BacSi.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Đơn thuốc đã lưu của một lượt khám cùng thông tin bác sĩ, bệnh nhân và chẩn đoán, dùng để xem lại và in.
 */
public class PrescriptionPrintData {

    private String doctorName;
    private String specialtyName;
    private String patientName;
    private LocalDate patientDob;
    private String patientGender;
    private LocalDate workDate;
    private LocalTime startTime;
    private String diagnosis;
    private LocalDate prescDate;
    private String note;
    private List<PrescriptionLine> lines = new ArrayList<>();

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getSpecialtyName() { return specialtyName; }
    public void setSpecialtyName(String specialtyName) { this.specialtyName = specialtyName; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public LocalDate getPatientDob() { return patientDob; }
    public void setPatientDob(LocalDate patientDob) { this.patientDob = patientDob; }

    public String getPatientGender() { return patientGender; }
    public void setPatientGender(String patientGender) { this.patientGender = patientGender; }

    public LocalDate getWorkDate() { return workDate; }
    public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public LocalDate getPrescDate() { return prescDate; }
    public void setPrescDate(LocalDate prescDate) { this.prescDate = prescDate; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public List<PrescriptionLine> getLines() { return lines; }
    public void setLines(List<PrescriptionLine> lines) { this.lines = lines; }

}

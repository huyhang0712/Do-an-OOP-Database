package com.clinic.main.BenhNhan.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Một lần khám đã hoàn thành: kết quả khám và đơn thuốc đi kèm (nếu có).
 */
public class MedicalHistoryItem {

    private int appointmentId;
    private LocalDate workDate;
    private LocalTime startTime;
    private String doctorName;
    private String specialtyName;
    private int recordId;
    private String symptoms;
    private String vitalSigns;
    private String clinicalNote;
    private String diagnosis;
    private String treatmentPlan;
    private String labResults;
    private int prescriptionId;
    private LocalDate prescDate;
    private String prescriptionNote;
    private List<PrescriptionLine> prescriptionLines = new ArrayList<>();

    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int appointmentId) { this.appointmentId = appointmentId; }

    public LocalDate getWorkDate() { return workDate; }
    public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getSpecialtyName() { return specialtyName; }
    public void setSpecialtyName(String specialtyName) { this.specialtyName = specialtyName; }

    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public String getVitalSigns() { return vitalSigns; }
    public void setVitalSigns(String vitalSigns) { this.vitalSigns = vitalSigns; }

    public String getClinicalNote() { return clinicalNote; }
    public void setClinicalNote(String clinicalNote) { this.clinicalNote = clinicalNote; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getTreatmentPlan() { return treatmentPlan; }
    public void setTreatmentPlan(String treatmentPlan) { this.treatmentPlan = treatmentPlan; }

    public String getLabResults() { return labResults; }
    public void setLabResults(String labResults) { this.labResults = labResults; }

    public int getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(int prescriptionId) { this.prescriptionId = prescriptionId; }

    public LocalDate getPrescDate() { return prescDate; }
    public void setPrescDate(LocalDate prescDate) { this.prescDate = prescDate; }

    public String getPrescriptionNote() { return prescriptionNote; }
    public void setPrescriptionNote(String prescriptionNote) { this.prescriptionNote = prescriptionNote; }

    public List<PrescriptionLine> getPrescriptionLines() { return prescriptionLines; }
    public void setPrescriptionLines(List<PrescriptionLine> prescriptionLines) { this.prescriptionLines = prescriptionLines; }

    public boolean hasPrescription() {
        return prescriptionId > 0;
    }

}

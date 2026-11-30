package com.clinic.DungChung.model;

/**
 * Model ánh xạ bảng MEDICAL_RECORD.
 */
public class MedicalRecord {

    /** Cột record_id */
    private int recordId;
    /** Cột appointment_id */
    private int appointmentId;
    /** Cột symptoms */
    private String symptoms;
    /** Cột vital_signs */
    private String vitalSigns;
    /** Cột clinical_note */
    private String clinicalNote;
    /** Cột diagnosis */
    private String diagnosis;
    /** Cột treatment_plan */
    private String treatmentPlan;
    /** Cột lab_results */
    private String labResults;

    public MedicalRecord() {
    }

    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getVitalSigns() {
        return vitalSigns;
    }

    public void setVitalSigns(String vitalSigns) {
        this.vitalSigns = vitalSigns;
    }

    public String getClinicalNote() {
        return clinicalNote;
    }

    public void setClinicalNote(String clinicalNote) {
        this.clinicalNote = clinicalNote;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getTreatmentPlan() {
        return treatmentPlan;
    }

    public void setTreatmentPlan(String treatmentPlan) {
        this.treatmentPlan = treatmentPlan;
    }

    public String getLabResults() {
        return labResults;
    }

    public void setLabResults(String labResults) {
        this.labResults = labResults;
    }

    @Override
    public String toString() {
        return "MedicalRecord{" +
                "recordId=" + recordId +
                ", appointmentId=" + appointmentId +
                ", symptoms='" + symptoms + "'" +
                ", vitalSigns='" + vitalSigns + "'" +
                ", clinicalNote='" + clinicalNote + "'" +
                ", diagnosis='" + diagnosis + "'" +
                ", treatmentPlan='" + treatmentPlan + "'" +
                ", labResults='" + labResults + "'" +
                "}";
    }
}

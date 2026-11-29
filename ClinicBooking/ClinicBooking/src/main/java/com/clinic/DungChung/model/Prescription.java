package com.clinic.DungChung.model;

import java.time.LocalDate;

/**
 * Model ánh xạ bảng PRESCRIPTION.
 */
public class Prescription {

    /** Cột prescription_id */
    private int prescriptionId;
    /** Cột record_id */
    private int recordId;
    /** Cột presc_date */
    private LocalDate prescDate;
    /** Cột note */
    private String note;

    public Prescription() {
    }

    public int getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(int prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
    }

    public LocalDate getPrescDate() {
        return prescDate;
    }

    public void setPrescDate(LocalDate prescDate) {
        this.prescDate = prescDate;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    @Override
    public String toString() {
        return "Prescription{" +
                "prescriptionId=" + prescriptionId +
                ", recordId=" + recordId +
                ", prescDate=" + prescDate +
                ", note='" + note + "'" +
                "}";
    }
}

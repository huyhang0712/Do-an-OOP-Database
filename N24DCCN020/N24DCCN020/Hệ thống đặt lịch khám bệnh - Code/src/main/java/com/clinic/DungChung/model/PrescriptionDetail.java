package com.clinic.DungChung.model;

/**
 * Model ánh xạ bảng PRESCRIPTION_DETAIL.
 */
public class PrescriptionDetail {

    /** Cột detail_id */
    private int detailId;
    /** Cột prescription_id */
    private int prescriptionId;
    /** Cột medicine_id */
    private int medicineId;
    /** Cột quantity */
    private int quantity;
    /** Cột unit */
    private String unit;
    /** Cột dosage */
    private String dosage;
    /** Cột instruction */
    private String instruction;

    public PrescriptionDetail() {
    }

    public int getDetailId() {
        return detailId;
    }

    public void setDetailId(int detailId) {
        this.detailId = detailId;
    }

    public int getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(int prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public int getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(int medicineId) {
        this.medicineId = medicineId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getInstruction() {
        return instruction;
    }

    public void setInstruction(String instruction) {
        this.instruction = instruction;
    }

    @Override
    public String toString() {
        return "PrescriptionDetail{" +
                "detailId=" + detailId +
                ", prescriptionId=" + prescriptionId +
                ", medicineId=" + medicineId +
                ", quantity=" + quantity +
                ", unit='" + unit + "'" +
                ", dosage='" + dosage + "'" +
                ", instruction='" + instruction + "'" +
                "}";
    }
}

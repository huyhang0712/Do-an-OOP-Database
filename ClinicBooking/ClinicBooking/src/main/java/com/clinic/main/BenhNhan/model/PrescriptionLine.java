package com.clinic.main.BenhNhan.model;

/**
 * Một dòng thuốc trong đơn (PRESCRIPTION_DETAIL JOIN MEDICINE).
 */
public class PrescriptionLine {

    private String medicineName;
    private int quantity;
    private String unit;
    private String dosage;
    private String instruction;

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getInstruction() { return instruction; }
    public void setInstruction(String instruction) { this.instruction = instruction; }

}

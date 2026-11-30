package com.clinic.DungChung.model;

import java.math.BigDecimal;

/**
 * Model ánh xạ bảng MEDICINE.
 */
public class Medicine {

    /** Cột medicine_id */
    private int medicineId;
    /** Cột name */
    private String name;
    /** Cột active_ing */
    private String activeIng;
    /** Cột unit */
    private String unit;
    /** Cột price */
    private BigDecimal price;
    /** Cột instruction */
    private String instruction;
    /** Cột is_active */
    private boolean active;

    public Medicine() {
    }

    public int getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(int medicineId) {
        this.medicineId = medicineId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getActiveIng() {
        return activeIng;
    }

    public void setActiveIng(String activeIng) {
        this.activeIng = activeIng;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getInstruction() {
        return instruction;
    }

    public void setInstruction(String instruction) {
        this.instruction = instruction;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Medicine{" +
                "medicineId=" + medicineId +
                ", name='" + name + "'" +
                ", activeIng='" + activeIng + "'" +
                ", unit='" + unit + "'" +
                ", price=" + price +
                ", instruction='" + instruction + "'" +
                ", active=" + active +
                "}";
    }
}

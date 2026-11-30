package com.clinic.DungChung.model;

/**
 * Model ánh xạ bảng SPECIALTY.
 */
public class Specialty {

    /** Cột specialty_id */
    private int specialtyId;
    /** Cột name */
    private String name;
    /** Cột description */
    private String description;
    /** Cột is_active */
    private boolean active;

    public Specialty() {
    }

    public int getSpecialtyId() {
        return specialtyId;
    }

    public void setSpecialtyId(int specialtyId) {
        this.specialtyId = specialtyId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Specialty{" +
                "specialtyId=" + specialtyId +
                ", name='" + name + "'" +
                ", description='" + description + "'" +
                ", active=" + active +
                "}";
    }
}

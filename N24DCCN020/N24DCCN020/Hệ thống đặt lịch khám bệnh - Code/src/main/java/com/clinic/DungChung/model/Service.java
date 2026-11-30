package com.clinic.DungChung.model;

import java.math.BigDecimal;

/**
 * Model ánh xạ bảng SERVICE.
 */
public class Service {

    /** Cột service_id */
    private int serviceId;
    /** Cột name */
    private String name;
    /** Cột description */
    private String description;
    /** Cột price */
    private BigDecimal price;
    /** Cột is_active */
    private boolean active;

    public Service() {
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Service{" +
                "serviceId=" + serviceId +
                ", name='" + name + "'" +
                ", description='" + description + "'" +
                ", price=" + price +
                ", active=" + active +
                "}";
    }
}

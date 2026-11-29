package com.clinic.DungChung.model;

import java.math.BigDecimal;

/**
 * Model ánh xạ bảng APPOINTMENT_SERVICE.
 */
public class AppointmentService {

    /** Cột aps_id */
    private int apsId;
    /** Cột appointment_id */
    private int appointmentId;
    /** Cột service_id */
    private int serviceId;
    /** Cột unit_price */
    private BigDecimal unitPrice;

    public AppointmentService() {
    }

    public int getApsId() {
        return apsId;
    }

    public void setApsId(int apsId) {
        this.apsId = apsId;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    @Override
    public String toString() {
        return "AppointmentService{" +
                "apsId=" + apsId +
                ", appointmentId=" + appointmentId +
                ", serviceId=" + serviceId +
                ", unitPrice=" + unitPrice +
                "}";
    }
}

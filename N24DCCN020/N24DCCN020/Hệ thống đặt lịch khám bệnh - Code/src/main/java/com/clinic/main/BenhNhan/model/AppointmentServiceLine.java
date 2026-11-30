package com.clinic.main.BenhNhan.model;

import java.math.BigDecimal;

/**
 * Một dịch vụ đã chọn trong lịch hẹn (APPOINTMENT_SERVICE JOIN SERVICE), đơn giá là giá tại thời điểm đặt.
 */
public class AppointmentServiceLine {

    private String serviceName;
    private BigDecimal unitPrice;

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
}

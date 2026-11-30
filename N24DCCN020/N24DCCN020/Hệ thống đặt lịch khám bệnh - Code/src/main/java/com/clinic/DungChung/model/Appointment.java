package com.clinic.DungChung.model;

import java.math.BigDecimal;

/**
 * Model ánh xạ bảng APPOINTMENT.
 */
public class Appointment {

    /** Cột appointment_id */
    private int appointmentId;
    /** Cột patient_id */
    private int patientId;
    /** Cột schedule_id */
    private int scheduleId;
    /** Cột reason */
    private String reason;
    /** Cột status */
    private AppointmentStatus status;
    /** Cột est_cost */
    private BigDecimal estCost;
    /** Cột note */
    private String note;

    public Appointment() {
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public BigDecimal getEstCost() {
        return estCost;
    }

    public void setEstCost(BigDecimal estCost) {
        this.estCost = estCost;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "appointmentId=" + appointmentId +
                ", patientId=" + patientId +
                ", scheduleId=" + scheduleId +
                ", reason='" + reason + "'" +
                ", status=" + status +
                ", estCost=" + estCost +
                ", note='" + note + "'" +
                "}";
    }
}

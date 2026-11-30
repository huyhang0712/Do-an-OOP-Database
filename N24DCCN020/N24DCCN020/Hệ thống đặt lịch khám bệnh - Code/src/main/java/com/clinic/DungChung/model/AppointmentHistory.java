package com.clinic.DungChung.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng APPOINTMENT_HISTORY.
 */
public class AppointmentHistory {

    /** Cột history_id */
    private int historyId;
    /** Cột appointment_id */
    private int appointmentId;
    /** Cột changed_id */
    private int changedId;
    /** Cột old_status */
    private AppointmentStatus oldStatus;
    /** Cột new_status */
    private AppointmentStatus newStatus;
    /** Cột reason */
    private String reason;
    /** Cột changed_at */
    private LocalDateTime changedAt;

    public AppointmentHistory() {
    }

    public int getHistoryId() {
        return historyId;
    }

    public void setHistoryId(int historyId) {
        this.historyId = historyId;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public int getChangedId() {
        return changedId;
    }

    public void setChangedId(int changedId) {
        this.changedId = changedId;
    }

    public AppointmentStatus getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(AppointmentStatus oldStatus) {
        this.oldStatus = oldStatus;
    }

    public AppointmentStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(AppointmentStatus newStatus) {
        this.newStatus = newStatus;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }

    @Override
    public String toString() {
        return "AppointmentHistory{" +
                "historyId=" + historyId +
                ", appointmentId=" + appointmentId +
                ", changedId=" + changedId +
                ", oldStatus=" + oldStatus +
                ", newStatus=" + newStatus +
                ", reason='" + reason + "'" +
                ", changedAt=" + changedAt +
                "}";
    }
}

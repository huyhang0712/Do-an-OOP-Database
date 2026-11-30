package com.clinic.main.BacSi.model;

import com.clinic.DungChung.model.AppointmentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Lịch hẹn của một bác sĩ kèm thông tin liên hệ bệnh nhân và mã phiếu khám
 * (kết quả JOIN APPOINTMENT - SCHEDULE - PATIENT - USER - MEDICAL_RECORD).
 */
public class DoctorAppointment {

    private int appointmentId;
    private int scheduleId;
    private int patientId;
    private String patientName;
    private String phone;
    private String email;
    private LocalDate workDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private AppointmentStatus status;
    private String reason;
    private int recordId;

    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int appointmentId) { this.appointmentId = appointmentId; }

    public int getScheduleId() { return scheduleId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getWorkDate() { return workDate; }
    public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }

    /** Thời điểm bắt đầu buổi khám. */
    public LocalDateTime getStart() {
        return LocalDateTime.of(workDate, startTime);
    }

    /** Lịch hẹn đã có phiếu khám được lưu. */
    public boolean hasRecord() {
        return recordId > 0;
    }

}

package com.clinic.main.BenhNhan.model;

import com.clinic.DungChung.model.AppointmentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Lịch hẹn kèm thông tin bác sĩ, chuyên khoa và giờ khám (kết quả JOIN APPOINTMENT - SCHEDULE - DOCTOR - SPECIALTY).
 */
public class AppointmentInfo {

    private int appointmentId;
    private int patientId;
    private int scheduleId;
    private int doctorId;
    private String doctorName;
    private String specialtyName;
    private LocalDate workDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private AppointmentStatus status;
    private String reason;
    private BigDecimal estCost;
    private String note;

    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int appointmentId) { this.appointmentId = appointmentId; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public int getScheduleId() { return scheduleId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getSpecialtyName() { return specialtyName; }
    public void setSpecialtyName(String specialtyName) { this.specialtyName = specialtyName; }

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

    public BigDecimal getEstCost() { return estCost; }
    public void setEstCost(BigDecimal estCost) { this.estCost = estCost; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    /** Thời điểm bắt đầu buổi khám. */
    public LocalDateTime getStart() {
        return LocalDateTime.of(workDate, startTime);
    }

}

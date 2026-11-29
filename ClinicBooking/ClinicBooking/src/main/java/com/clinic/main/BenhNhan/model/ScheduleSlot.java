package com.clinic.main.BenhNhan.model;

import com.clinic.DungChung.model.Schedule;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Một ca khám (SCHEDULE) kèm thông tin bác sĩ và số lịch đã đặt (không tính lịch đã hủy).
 */
public class ScheduleSlot {

    private Schedule schedule;
    private String doctorName;
    private String specialtyName;
    private BigDecimal consultationFee;
    private int booked;

    public Schedule getSchedule() { return schedule; }
    public void setSchedule(Schedule schedule) { this.schedule = schedule; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getSpecialtyName() { return specialtyName; }
    public void setSpecialtyName(String specialtyName) { this.specialtyName = specialtyName; }

    public BigDecimal getConsultationFee() { return consultationFee; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; }

    public int getBooked() { return booked; }
    public void setBooked(int booked) { this.booked = booked; }

    /** Số chỗ còn trống của ca. */
    public int getRemaining() {
        return Math.max(0, schedule.getMaxPatients() - booked);
    }

    public boolean isAvailable() {
        return getRemaining() > 0;
    }

    /** Thời điểm bắt đầu ca khám. */
    public LocalDateTime getStart() {
        return LocalDateTime.of(schedule.getWorkDate(), schedule.getStartTime());
    }

}

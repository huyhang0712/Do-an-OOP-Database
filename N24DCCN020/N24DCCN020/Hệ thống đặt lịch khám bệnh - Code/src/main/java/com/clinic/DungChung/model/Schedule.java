package com.clinic.DungChung.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Model ánh xạ bảng SCHEDULE.
 */
public class Schedule {

    /** Cột schedule_id */
    private int scheduleId;
    /** Cột doctor_id */
    private int doctorId;
    /** Cột work_date */
    private LocalDate workDate;
    /** Cột start_time */
    private LocalTime startTime;
    /** Cột end_time */
    private LocalTime endTime;
    /** Cột max_patients */
    private int maxPatients;

    public Schedule() {
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        this.workDate = workDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public int getMaxPatients() {
        return maxPatients;
    }

    public void setMaxPatients(int maxPatients) {
        this.maxPatients = maxPatients;
    }

    @Override
    public String toString() {
        return "Schedule{" +
                "scheduleId=" + scheduleId +
                ", doctorId=" + doctorId +
                ", workDate=" + workDate +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", maxPatients=" + maxPatients +
                "}";
    }
}

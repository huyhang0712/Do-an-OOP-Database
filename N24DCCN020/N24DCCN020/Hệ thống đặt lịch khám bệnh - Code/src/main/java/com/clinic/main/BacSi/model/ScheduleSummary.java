package com.clinic.main.BacSi.model;

import com.clinic.DungChung.model.Schedule;

import java.time.LocalDateTime;

/**
 * Một ca làm việc (SCHEDULE) của bác sĩ kèm số lịch đã đặt (không tính lịch đã hủy).
 */
public class ScheduleSummary {

    private Schedule schedule;
    private int booked;

    public Schedule getSchedule() { return schedule; }
    public void setSchedule(Schedule schedule) { this.schedule = schedule; }

    public int getBooked() { return booked; }
    public void setBooked(int booked) { this.booked = booked; }

    /** Số chỗ còn trống của ca. */
    public int getRemaining() {
        return Math.max(0, schedule.getMaxPatients() - booked);
    }

    public boolean isAvailable() {
        return getRemaining() > 0;
    }

    /** Thời điểm bắt đầu ca. */
    public LocalDateTime getStart() {
        return LocalDateTime.of(schedule.getWorkDate(), schedule.getStartTime());
    }

}

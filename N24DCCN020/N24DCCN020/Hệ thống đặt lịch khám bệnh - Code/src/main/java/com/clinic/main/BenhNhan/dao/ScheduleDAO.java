package com.clinic.main.BenhNhan.dao;

import com.clinic.DungChung.model.Schedule;
import com.clinic.main.BenhNhan.model.ScheduleSlot;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

/**
 * Truy cập bảng SCHEDULE (ca khám của bác sĩ).
 */
public interface ScheduleDAO {

    /**
     * Tìm các ca khám của bác sĩ/chuyên khoa đang hoạt động trong khoảng ngày, kèm số lịch đã đặt.
     *
     * @param doctorId    lọc theo bác sĩ (null = không lọc)
     * @param specialtyId lọc theo chuyên khoa (null = không lọc)
     */
    List<ScheduleSlot> findSlots(Integer doctorId, Integer specialtyId, LocalDate from, LocalDate to);

    /** Tìm một ca khám theo mã (bác sĩ phải đang hoạt động); trả null nếu không có. */
    ScheduleSlot findSlotById(int scheduleId);

    /** Khóa dòng ca khám (SELECT ... FOR UPDATE) trong transaction để chống đặt vượt chỗ. */
    Schedule lockById(Connection conn, int scheduleId);

    /**
     * Kiểm tra TRONG transaction: bác sĩ của ca còn hoạt động (DOCTOR.is_active), chuyên khoa còn hoạt động
     * và tài khoản bác sĩ (USER.is_active) không bị khóa.
     */
    boolean isBookable(Connection conn, int scheduleId);
}

package com.clinic.main.BacSi.dao;

import com.clinic.DungChung.model.Schedule;
import com.clinic.main.BacSi.model.ScheduleSummary;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Truy cập bảng SCHEDULE (ca làm việc) của một bác sĩ.
 */
public interface ScheduleDAO {

    /** Các ca của bác sĩ trong khoảng ngày kèm số lịch đã đặt, theo thứ tự thời gian. */
    List<ScheduleSummary> findByDoctor(int doctorId, LocalDate from, LocalDate to);

    /** Khóa dòng ca (FOR UPDATE) nếu ca thuộc bác sĩ này; trả null nếu không có hoặc không phải của bác sĩ. */
    Schedule lockByDoctor(Connection conn, int doctorId, int scheduleId);

    /**
     * Bác sĩ đã có ca khác giao nhau về thời gian trong ngày chưa.
     *
     * @param excludeScheduleId bỏ qua ca này (dùng khi sửa ca; truyền 0 nếu không cần)
     */
    boolean existsOverlap(Connection conn, int doctorId, LocalDate workDate, LocalTime start, LocalTime end,
                          int excludeScheduleId);

    /** Thêm ca trong transaction của conn; trả về schedule_id vừa sinh. */
    int insert(Connection conn, Schedule schedule);

    /** Cập nhật ngày, giờ và số bệnh nhân tối đa của ca thuộc bác sĩ. */
    boolean update(Connection conn, Schedule schedule);

    /** Xóa ca thuộc bác sĩ. */
    boolean delete(Connection conn, int doctorId, int scheduleId);
}

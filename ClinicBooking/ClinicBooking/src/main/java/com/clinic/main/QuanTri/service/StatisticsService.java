package com.clinic.main.QuanTri.service;

import com.clinic.DungChung.exception.ValidationException;
import com.clinic.main.QuanTri.dao.StatisticsDAO;
import com.clinic.main.QuanTri.dao.impl.StatisticsDAOImpl;
import com.clinic.main.QuanTri.model.StatTable;
import com.clinic.main.QuanTri.model.Statistics;
import java.time.LocalDate;

/** Thống kê lịch hẹn, bệnh nhân và lượt khám trực tiếp từ database theo ngày khám. */
public class StatisticsService {
    private final StatisticsDAO dao;

    public StatisticsService() {
        this(new StatisticsDAOImpl());
    }

    public StatisticsService(StatisticsDAO dao) {
        this.dao = dao;
    }

    /** @param groupBy "DAY" | "WEEK" | "MONTH" */
    public Statistics compute(LocalDate from, LocalDate to, String groupBy) throws ValidationException {
        if (from == null || to == null) {
            throw new ValidationException("Vui lòng chọn khoảng ngày thống kê.");
        }
        if (from.isAfter(to)) {
            throw new ValidationException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
        }
        if (from.plusYears(5).isBefore(to)) {
            throw new ValidationException("Khoảng thống kê tối đa 5 năm.");
        }
        Statistics s = new Statistics();
        s.appointmentsByPeriod = dao.appointmentsByPeriod(from, to, groupBy);
        for (Object[] row : s.appointmentsByPeriod.rows) {
            s.totalAppointments += (Integer) row[1];
            s.totalCompleted += (Integer) row[4];
            s.totalCancelled += (Integer) row[5];
        }
        StatTable byDoctor = dao.visitsByDoctor(from, to);
        s.visitsByDoctor = byDoctor;
        s.visitsBySpecialty = dao.visitsBySpecialty(from, to);
        s.totalPatientsAll = dao.countAllPatients();
        s.patientsExamined = dao.countPatientsExamined(from, to);
        return s;
    }
}

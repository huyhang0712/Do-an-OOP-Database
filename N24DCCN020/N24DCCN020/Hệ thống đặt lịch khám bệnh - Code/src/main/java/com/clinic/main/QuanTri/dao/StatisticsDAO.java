package com.clinic.main.QuanTri.dao;

import com.clinic.main.QuanTri.model.StatTable;
import java.time.LocalDate;

public interface StatisticsDAO {
    /** @param groupBy "DAY", "WEEK" hoặc "MONTH" (theo ngày khám của ca) */
    StatTable appointmentsByPeriod(LocalDate from, LocalDate to, String groupBy);

    StatTable visitsByDoctor(LocalDate from, LocalDate to);

    StatTable visitsBySpecialty(LocalDate from, LocalDate to);

    int countAllPatients();

    /** Số bệnh nhân khác nhau đã hoàn thành khám trong khoảng ngày. */
    int countPatientsExamined(LocalDate from, LocalDate to);
}

package com.clinic.main.QuanTri.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.main.QuanTri.dao.StatisticsDAO;
import com.clinic.main.QuanTri.model.StatTable;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/** Thống kê trực tiếp từ database (T-SQL). Các giá trị trạng thái dùng literal N'...' để giữ đúng tiếng Việt. */
public class StatisticsDAOImpl extends BaseDAO implements StatisticsDAO {

    @Override
    public StatTable appointmentsByPeriod(LocalDate from, LocalDate to, String groupBy) {
        // Biểu thức nhãn kỳ; SQL Server không cho GROUP BY theo bí danh nên gom trong truy vấn con
        final String periodExpr;
        switch (groupBy) {
            case "WEEK":
                // tuần ISO: "năm ISO-Ttuần" (năm ISO tính theo ngày thứ Năm của tuần đó)
                periodExpr = "CONCAT(CAST(YEAR(DATEADD(day, 26 - DATEPART(ISO_WEEK, s.work_date), s.work_date)) AS varchar(4)), "
                        + "'-T', RIGHT('0' + CAST(DATEPART(ISO_WEEK, s.work_date) AS varchar(2)), 2))";
                break;
            case "MONTH":
                periodExpr = "CONVERT(varchar(7), s.work_date, 23)";   // yyyy-MM
                break;
            default:
                periodExpr = "CONVERT(varchar(10), s.work_date, 23)";  // yyyy-MM-dd
                break;
        }
        String sql = "SELECT t.period, COUNT(*) AS total, "
                + "SUM(CASE WHEN t.status = N'Đã xác nhận' THEN 1 ELSE 0 END) AS confirmed, "
                + "SUM(CASE WHEN t.status = N'Đang khám' THEN 1 ELSE 0 END) AS in_progress, "
                + "SUM(CASE WHEN t.status = N'Hoàn thành' THEN 1 ELSE 0 END) AS completed, "
                + "SUM(CASE WHEN t.status = N'Đã hủy' THEN 1 ELSE 0 END) AS cancelled "
                + "FROM (SELECT " + periodExpr + " AS period, a.status AS status "
                + "      FROM APPOINTMENT a JOIN SCHEDULE s ON s.schedule_id = a.schedule_id "
                + "      WHERE s.work_date BETWEEN ? AND ?) t "
                + "GROUP BY t.period ORDER BY t.period";
        StatTable t = new StatTable("Kỳ", "Tổng lịch hẹn", "Đã xác nhận", "Đang khám", "Hoàn thành", "Đã hủy");
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    t.rows.add(new Object[]{rs.getString("period"), rs.getInt("total"), rs.getInt("confirmed"),
                            rs.getInt("in_progress"), rs.getInt("completed"), rs.getInt("cancelled")});
                }
            }
            return t;
        } catch (SQLException e) {
            throw wrap("thống kê lịch hẹn", e);
        }
    }

    @Override
    public StatTable visitsByDoctor(LocalDate from, LocalDate to) {
        String sql = "SELECT d.full_name, sp.name AS specialty, COUNT(a.appointment_id) AS visits, "
                + "COUNT(DISTINCT a.patient_id) AS patients FROM DOCTOR d "
                + "JOIN SPECIALTY sp ON sp.specialty_id = d.specialty_id "
                + "LEFT JOIN SCHEDULE s ON s.doctor_id = d.doctor_id AND s.work_date BETWEEN ? AND ? "
                + "LEFT JOIN APPOINTMENT a ON a.schedule_id = s.schedule_id AND a.status = N'Hoàn thành' "
                + "GROUP BY d.doctor_id, d.full_name, sp.name ORDER BY COUNT(a.appointment_id) DESC, d.full_name";
        return visits(sql, from, to, "Bác sĩ", "Chuyên khoa", "Lượt khám", "Số bệnh nhân");
    }

    @Override
    public StatTable visitsBySpecialty(LocalDate from, LocalDate to) {
        String sql = "SELECT sp.name AS specialty, COUNT(a.appointment_id) AS visits, "
                + "COUNT(DISTINCT a.patient_id) AS patients FROM SPECIALTY sp "
                + "LEFT JOIN DOCTOR d ON d.specialty_id = sp.specialty_id "
                + "LEFT JOIN SCHEDULE s ON s.doctor_id = d.doctor_id AND s.work_date BETWEEN ? AND ? "
                + "LEFT JOIN APPOINTMENT a ON a.schedule_id = s.schedule_id AND a.status = N'Hoàn thành' "
                + "GROUP BY sp.specialty_id, sp.name ORDER BY COUNT(a.appointment_id) DESC, sp.name";
        return visits(sql, from, to, "Chuyên khoa", "Lượt khám", "Số bệnh nhân");
    }

    private StatTable visits(String sql, LocalDate from, LocalDate to, String... columns) {
        StatTable t = new StatTable(columns);
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[columns.length];
                    for (int i = 0; i < columns.length; i++) {
                        row[i] = rs.getObject(i + 1);
                    }
                    t.rows.add(row);
                }
            }
            return t;
        } catch (SQLException e) {
            throw wrap("thống kê lượt khám", e);
        }
    }

    @Override
    public int countAllPatients() {
        return scalar("SELECT COUNT(*) FROM PATIENT", null, null);
    }

    @Override
    public int countPatientsExamined(LocalDate from, LocalDate to) {
        return scalar("SELECT COUNT(DISTINCT a.patient_id) FROM APPOINTMENT a JOIN SCHEDULE s ON s.schedule_id = a.schedule_id "
                + "WHERE a.status = N'Hoàn thành' AND s.work_date BETWEEN ? AND ?", from, to);
    }

    private int scalar(String sql, LocalDate from, LocalDate to) {
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (from != null) {
                ps.setDate(1, Date.valueOf(from));
                ps.setDate(2, Date.valueOf(to));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw wrap("thống kê", e);
        }
    }
}

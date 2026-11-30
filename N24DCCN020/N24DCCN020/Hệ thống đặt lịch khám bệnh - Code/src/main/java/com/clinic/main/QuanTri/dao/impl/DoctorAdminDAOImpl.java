package com.clinic.main.QuanTri.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.main.QuanTri.dao.DoctorAdminDAO;
import com.clinic.main.QuanTri.model.DoctorInput;
import com.clinic.main.QuanTri.model.DoctorRow;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class DoctorAdminDAOImpl extends BaseDAO implements DoctorAdminDAO {
    private static final String SELECT =
            "SELECT d.doctor_id, d.user_id, d.specialty_id, sp.name AS specialty_name, d.full_name, "
            + "u.email, u.phone, d.dob, d.gender, d.address, d.qualification, d.experience, d.bio, "
            + "d.consultation_fee, d.is_active, u.is_active AS account_active "
            + "FROM DOCTOR d JOIN SPECIALTY sp ON sp.specialty_id = d.specialty_id "
            + "LEFT JOIN [USER] u ON u.user_id = d.user_id ";

    @Override
    public List<DoctorRow> search(String keyword, Integer specialtyId) {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1 = 1");
        String kw = keyword == null ? "" : keyword.trim();
        if (!kw.isEmpty()) {
            sql.append(" AND (d.full_name LIKE ? OR u.email LIKE ? OR u.phone LIKE ? OR d.qualification LIKE ?)");
        }
        if (specialtyId != null) {
            sql.append(" AND d.specialty_id = ?");
        }
        sql.append(" ORDER BY d.full_name");
        List<DoctorRow> list = new ArrayList<>();
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int i = 1;
            if (!kw.isEmpty()) {
                String like = "%" + kw + "%";
                for (int k = 0; k < 4; k++) {
                    ps.setString(i++, like);
                }
            }
            if (specialtyId != null) {
                ps.setInt(i, specialtyId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw wrap("đọc danh sách bác sĩ", e);
        }
    }

    @Override
    public DoctorRow findById(int doctorId) {
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(SELECT + "WHERE d.doctor_id = ?")) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw wrap("đọc bác sĩ", e);
        }
    }

    @Override
    public DoctorRow findByUserId(Connection conn, int userId) {
        // khóa hồ sơ bác sĩ của tài khoản trước (T-SQL: gợi ý khóa đặt ở tên bảng, không có FOR UPDATE)
        try (PreparedStatement lock = conn.prepareStatement(
                "SELECT doctor_id FROM DOCTOR WITH (UPDLOCK, ROWLOCK) WHERE user_id = ?")) {
            lock.setInt(1, userId);
            lock.executeQuery().close();
        } catch (SQLException e) {
            throw wrap("khóa hồ sơ bác sĩ của tài khoản", e);
        }
        try (PreparedStatement ps = conn.prepareStatement(SELECT + "WHERE d.user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw wrap("đọc hồ sơ bác sĩ của tài khoản", e);
        }
    }

    @Override
    public int insert(Connection conn, int userId, DoctorInput in) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO DOCTOR (user_id, specialty_id, full_name, dob, gender, address, qualification, experience, "
                + "bio, consultation_fee, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.setInt(2, in.specialtyId);
            ps.setString(3, in.fullName);
            setNullableDate(ps, 4, in.dob);
            setNullableString(ps, 5, in.gender);
            setNullableString(ps, 6, in.address);
            setNullableString(ps, 7, in.qualification);
            setNullableInt(ps, 8, in.experience);
            setNullableString(ps, 9, in.bio);
            ps.setBigDecimal(10, in.consultationFee);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            throw wrap("thêm hồ sơ bác sĩ", e);
        }
    }

    @Override
    public boolean update(Connection conn, int doctorId, DoctorInput in) {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE DOCTOR SET specialty_id = ?, full_name = ?, dob = ?, gender = ?, address = ?, qualification = ?, "
                + "experience = ?, bio = ?, consultation_fee = ? WHERE doctor_id = ?")) {
            ps.setInt(1, in.specialtyId);
            ps.setString(2, in.fullName);
            setNullableDate(ps, 3, in.dob);
            setNullableString(ps, 4, in.gender);
            setNullableString(ps, 5, in.address);
            setNullableString(ps, 6, in.qualification);
            setNullableInt(ps, 7, in.experience);
            setNullableString(ps, 8, in.bio);
            ps.setBigDecimal(9, in.consultationFee);
            ps.setInt(10, doctorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("cập nhật hồ sơ bác sĩ", e);
        }
    }

    @Override
    public boolean setActive(Connection conn, int doctorId, boolean active) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE DOCTOR SET is_active = ? WHERE doctor_id = ?")) {
            ps.setBoolean(1, active);
            ps.setInt(2, doctorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("đổi trạng thái hoạt động của bác sĩ", e);
        }
    }

    @Override
    public void updateFullNameByUser(Connection conn, int userId, String fullName) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE DOCTOR SET full_name = ? WHERE user_id = ?")) {
            ps.setString(1, fullName);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("đồng bộ họ tên bác sĩ", e);
        }
    }

    @Override
    public int countOpenAppointments(Connection conn, int doctorId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM APPOINTMENT a JOIN SCHEDULE s ON s.schedule_id = a.schedule_id "
                + "WHERE s.doctor_id = ? AND a.status IN (N'Đã xác nhận', N'Đang khám')")) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw wrap("đếm lịch hẹn của bác sĩ", e);
        }
    }

    private DoctorRow map(ResultSet rs) throws SQLException {
        DoctorRow r = new DoctorRow();
        r.doctorId = rs.getInt("doctor_id");
        r.userId = getInteger(rs, "user_id");
        r.specialtyId = rs.getInt("specialty_id");
        r.specialtyName = rs.getString("specialty_name");
        r.fullName = rs.getString("full_name");
        r.email = rs.getString("email");
        r.phone = rs.getString("phone");
        r.dob = getLocalDate(rs, "dob");
        r.gender = rs.getString("gender");
        r.address = rs.getString("address");
        r.qualification = rs.getString("qualification");
        r.experience = getInteger(rs, "experience");
        r.bio = rs.getString("bio");
        r.consultationFee = rs.getBigDecimal("consultation_fee");
        r.doctorActive = rs.getBoolean("is_active");
        int acc = rs.getInt("account_active");
        r.accountActive = rs.wasNull() ? null : acc == 1;
        return r;
    }
}

package com.clinic.DungChung.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.dao.UserDAO;
import com.clinic.DungChung.exception.DataAccessException;
import com.clinic.DungChung.model.Role;
import com.clinic.DungChung.model.User;
import com.clinic.DungChung.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.ArrayList;

/**
 * Cài đặt UserDAO bằng JDBC + PreparedStatement.
 * Lưu ý: USER là từ khóa dành riêng của MySQL nên luôn đặt trong dấu backtick.
 */
public class UserDAOImpl extends BaseDAO implements UserDAO {

    private static final String COLUMNS = "user_id, full_name, email, password, phone, role, is_active";

    private static final String SQL_FIND_BY_ID = "SELECT " + COLUMNS + " FROM [USER] WHERE user_id = ?";
    private static final String SQL_FIND_BY_EMAIL = "SELECT " + COLUMNS + " FROM [USER] WHERE email = ?";
    private static final String SQL_FIND_BY_PHONE = "SELECT " + COLUMNS + " FROM [USER] WHERE phone = ?";
    private static final String SQL_EXISTS_EMAIL = "SELECT 1 FROM [USER] WHERE email = ?";
    private static final String SQL_EXISTS_PHONE = "SELECT 1 FROM [USER] WHERE phone = ?";
    private static final String SQL_INSERT =
            "INSERT INTO [USER] (full_name, email, password, phone, role, is_active) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE_PASSWORD = "UPDATE [USER] SET password = ? WHERE user_id = ?";

    @Override
    public User findById(int userId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, userId);
            return queryOne(ps);
        } catch (SQLException e) {
            throw wrap("tìm tài khoản theo mã", e);
        }
    }

    @Override
    public User findByEmail(String email) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_EMAIL)) {
            ps.setString(1, email);
            return queryOne(ps);
        } catch (SQLException e) {
            throw wrap("tìm tài khoản theo email", e);
        }
    }

    @Override
    public User findByPhone(String phone) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_PHONE)) {
            ps.setString(1, phone);
            return queryOne(ps);
        } catch (SQLException e) {
            throw wrap("tìm tài khoản theo SĐT", e);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        return exists(SQL_EXISTS_EMAIL, email, "kiểm tra email");
    }

    @Override
    public boolean existsByPhone(String phone) {
        return exists(SQL_EXISTS_PHONE, phone, "kiểm tra SĐT");
    }

    @Override
    public int insert(Connection conn, User user) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFullName());
            setNullableString(ps, 2, user.getEmail());
            ps.setString(3, user.getPassword());
            setNullableString(ps, 4, user.getPhone());
            ps.setString(5, user.getRole().getDbValue());
            ps.setBoolean(6, user.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new DataAccessException("Không lấy được user_id vừa tạo");
        } catch (SQLException e) {
            throw wrap("thêm tài khoản", e);
        }
    }

    @Override
    public boolean updatePassword(int userId, String hashedPassword) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_PASSWORD)) {
            ps.setString(1, hashedPassword);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("cập nhật mật khẩu", e);
        }
    }

    // ---------------------------------------------------------------- helpers

    private User queryOne(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapRow(rs) : null;
        }
    }

    private boolean exists(String sql, String value, String action) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap(action, e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setPhone(rs.getString("phone"));
        try {
            u.setRole(Role.fromDb(rs.getString("role")));
        } catch (IllegalArgumentException e) {
            throw new DataAccessException("Dữ liệu USER.role không hợp lệ: " + e.getMessage(), e);
        }
        u.setActive(rs.getBoolean("is_active"));
        return u;
    }
    @Override
    public List<User> findAll() {
        return search(null, null);
    }

    @Override
    public List<User> search(String keyword, Role roleOrNull) {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS + " FROM [USER] WHERE 1 = 1");
        String kw = keyword == null ? "" : keyword.trim();
        if (!kw.isEmpty()) {
            sql.append(" AND (full_name LIKE ? OR email LIKE ? OR phone LIKE ?)");
        }
        if (roleOrNull != null) {
            sql.append(" AND role = ?");
        }
        sql.append(" ORDER BY user_id DESC");
        List<User> users = new ArrayList<>();
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int i = 1;
            if (!kw.isEmpty()) {
                String like = "%" + kw + "%";
                ps.setString(i++, like);
                ps.setString(i++, like);
                ps.setString(i++, like);
            }
            if (roleOrNull != null) {
                ps.setString(i, roleOrNull.getDbValue());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapRowTolerant(rs));
                }
            }
            return users;
        } catch (SQLException e) {
            throw wrap("lấy danh sách tài khoản", e);
        }
    }

    /** Như mapRow nhưng một role không hợp lệ chỉ làm dòng đó có role = null, không làm hỏng cả danh sách. */
    private User mapRowTolerant(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        try {
            u.setRole(Role.fromDb(rs.getString("role")));
        } catch (IllegalArgumentException e) {
            u.setRole(null);
        }
        u.setActive(rs.getBoolean("is_active"));
        return u;
    }

    @Override
    public User findByIdForUpdate(Connection conn, int userId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT " + COLUMNS + " FROM [USER] WITH (UPDLOCK, ROWLOCK) WHERE user_id = ?")) {
            ps.setInt(1, userId);
            return queryOne(ps);
        } catch (SQLException e) {
            throw wrap("khóa tài khoản để cập nhật", e);
        }
    }

    @Override
    public int countActiveAdminsForUpdate(Connection conn) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT user_id FROM [USER] WITH (UPDLOCK, HOLDLOCK) WHERE role = 'admin' AND is_active = 1");
             ResultSet rs = ps.executeQuery()) {
            int n = 0;
            while (rs.next()) {
                n++;
            }
            return n;
        } catch (SQLException e) {
            throw wrap("đếm quản trị viên đang hoạt động", e);
        }
    }

    @Override
    public boolean updatePassword(Connection conn, int userId, String hashedPassword) {
        return execUpdate(conn, SQL_UPDATE_PASSWORD, "cập nhật mật khẩu", hashedPassword, userId);
    }

    @Override
    public boolean updateActive(Connection conn, int userId, boolean active) {
        return execUpdate(conn, "UPDATE [USER] SET is_active = ? WHERE user_id = ?", "cập nhật trạng thái tài khoản",
                active, userId);
    }

    @Override
    public boolean updateRole(Connection conn, int userId, Role role) {
        return execUpdate(conn, "UPDATE [USER] SET role = ? WHERE user_id = ?", "cập nhật vai trò",
                role.getDbValue(), userId);
    }

    @Override
    public void syncProfileName(Connection conn, int userId, String fullName) {
        for (String table : new String[]{"PATIENT", "DOCTOR"}) {
            try (PreparedStatement ps = conn.prepareStatement("UPDATE " + table + " SET full_name = ? WHERE user_id = ?")) {
                ps.setString(1, fullName);
                ps.setInt(2, userId);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw wrap("đồng bộ họ tên sang hồ sơ " + table, e);
            }
        }
    }

    @Override
    public void ensurePatientProfile(Connection conn, int userId, String fullName) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO PATIENT (user_id, full_name) SELECT ?, ? "
                + "WHERE NOT EXISTS (SELECT 1 FROM PATIENT WHERE user_id = ?)")) {
            ps.setInt(1, userId);
            ps.setString(2, fullName);
            ps.setInt(3, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("tạo hồ sơ bệnh nhân", e);
        }
    }

    @Override
    public int countOpenPatientAppointments(Connection conn, int userId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM APPOINTMENT a JOIN PATIENT p ON p.patient_id = a.patient_id "
                + "WHERE p.user_id = ? AND a.status IN (N'Đã xác nhận', N'Đang khám')")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw wrap("đếm lịch hẹn của bệnh nhân", e);
        }
    }

    @Override
    public boolean existsByEmailExcluding(String email, int excludeUserId) {
        return existsExcluding("email", email, excludeUserId);
    }

    @Override
    public boolean existsByPhoneExcluding(String phone, int excludeUserId) {
        return existsExcluding("phone", phone, excludeUserId);
    }

    private boolean existsExcluding(String column, String value, int excludeUserId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM [USER] WHERE " + column + " = ? AND user_id <> ?")) {
            ps.setString(1, value);
            ps.setInt(2, excludeUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("kiểm tra trùng " + column, e);
        }
    }

    private boolean execUpdate(Connection conn, String sql, String action, Object value, int userId) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, value);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap(action, e);
        }
    }

    @Override
    public boolean updateActive(int userId, boolean active) {
        String sql = "UPDATE [USER] SET is_active = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi cập nhật trạng thái kích hoạt người dùng", e);
        }
    }

    @Override
    public boolean updateRole(int userId, Role role) {
        String sql = "UPDATE [USER] SET role = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role.getDbValue()); // cùng định dạng với lúc thêm (insert) và đọc (fromDb)
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi cập nhật vai trò người dùng", e);
        }
    }

    @Override
    public boolean updateProfile(Connection conn, int userId, String fullName, String email, String phone) {
        String sql = "UPDATE [USER] SET full_name = ?, email = ?, phone = ? WHERE user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            setNullableString(ps, 2, email);
            setNullableString(ps, 3, phone);
            ps.setInt(4, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("cập nhật thông tin tài khoản", e);
        }
    }
}

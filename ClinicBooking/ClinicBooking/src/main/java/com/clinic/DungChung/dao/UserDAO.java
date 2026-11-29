package com.clinic.DungChung.dao;

import com.clinic.DungChung.model.Role;
import com.clinic.DungChung.model.User;

import java.sql.Connection;
import java.util.List;

/**
 * Truy cập bảng USER.
 */
public interface UserDAO {

    /** Tìm theo mã; trả null nếu không có. */
    User findById(int userId);

    /** Tìm theo email; trả null nếu không có. */
    User findByEmail(String email);

    /** Tìm theo số điện thoại; trả null nếu không có. */
    User findByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    /** Thêm tài khoản trong transaction của conn; trả về user_id vừa sinh. */
    int insert(Connection conn, User user);

    /** Cập nhật mật khẩu (đã băm). Trả true nếu có dòng bị ảnh hưởng. */
    boolean updatePassword(int userId, String hashedPassword);

    // =======================================================
    // BỔ SUNG CÁC HÀM QUẢN TRỊ (ADMIN)
    // =======================================================

    /** Lấy toàn bộ danh sách người dùng trong hệ thống. */
    List<User> findAll();

    /** Cập nhật trạng thái kích hoạt tài khoản (true/false). */
    boolean updateActive(int userId, boolean active);

    /** Cập nhật vai trò người dùng (ADMIN, DOCTOR, RECEPTIONIST, PATIENT...). */
    boolean updateRole(int userId, Role role);

    /** Cập nhật họ tên, email, SĐT của tài khoản trong transaction của conn (email/SĐT rỗng được lưu là NULL). */
    boolean updateProfile(Connection conn, int userId, String fullName, String email, String phone);

    // ---- Bổ sung cho quản lý tài khoản (Admin), OTP và kiểm tra có khóa dòng
    /** Tìm theo họ tên/email/SĐT (rỗng = tất cả) và vai trò (null = tất cả). Dòng có role lỗi vẫn được trả về với role = null. */
    List<User> search(String keyword, Role roleOrNull);

    User findByIdForUpdate(Connection conn, int userId);

    /** Đếm admin đang hoạt động và khóa các dòng đó cho đến hết transaction (chống hai admin cùng khóa nhau). */
    int countActiveAdminsForUpdate(Connection conn);

    boolean updatePassword(Connection conn, int userId, String hashedPassword);

    boolean updateActive(Connection conn, int userId, boolean active);

    boolean updateRole(Connection conn, int userId, Role role);

    boolean existsByEmailExcluding(String email, int excludeUserId);

    boolean existsByPhoneExcluding(String phone, int excludeUserId);

    /** Đồng bộ họ tên sang hồ sơ PATIENT/DOCTOR gắn với tài khoản (nếu có). */
    void syncProfileName(Connection conn, int userId, String fullName);

    /** Tạo hồ sơ PATIENT nếu tài khoản chưa có. */
    void ensurePatientProfile(Connection conn, int userId, String fullName);

    /** Tài khoản có hồ sơ PATIENT và đang có lịch hẹn chưa kết thúc hay không. */
    int countOpenPatientAppointments(Connection conn, int userId);
}

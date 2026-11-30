package com.clinic.main.QuanTri.service;

import com.clinic.DungChung.dao.UserDAO;
import com.clinic.DungChung.dao.impl.UserDAOImpl;
import com.clinic.DungChung.exception.BusinessException;
import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.model.Role;
import com.clinic.DungChung.model.User;
import com.clinic.DungChung.service.ConfigKeys;
import com.clinic.DungChung.service.ConfigService;
import com.clinic.DungChung.util.PasswordUtil;
import com.clinic.DungChung.util.TransactionManager;
import com.clinic.DungChung.util.Validator;
import com.clinic.main.QuanTri.dao.DoctorAdminDAO;
import com.clinic.main.QuanTri.dao.SpecialtyAdminDAO;
import com.clinic.main.QuanTri.dao.impl.DoctorAdminDAOImpl;
import com.clinic.main.QuanTri.dao.impl.SpecialtyAdminDAOImpl;
import com.clinic.main.QuanTri.model.Credentials;
import com.clinic.main.QuanTri.model.DoctorInput;
import com.clinic.main.QuanTri.model.DoctorRow;
import java.math.BigDecimal;
import java.util.List;

/**
 * Quản lý tài khoản của Admin: xem/tìm, tạo tài khoản quản trị, cập nhật thông tin, khóa/mở khóa,
 * đặt lại mật khẩu và phân quyền. Mọi quy tắc (admin duy nhất, hồ sơ DOCTOR/PATIENT tương ứng, không tự khóa mình)
 * được kiểm tra ở tầng này, trong transaction và có khóa dòng, không chỉ ở giao diện.
 */
public class UserService {
    private final UserDAO userDAO;
    private final DoctorAdminDAO doctorDAO;
    private final SpecialtyAdminDAO specialtyDAO;
    private final ConfigService configService;

    public UserService() {
        this(new UserDAOImpl());
    }

    public UserService(UserDAO userDAO) {
        this(userDAO, new DoctorAdminDAOImpl(), new SpecialtyAdminDAOImpl(), new ConfigService());
    }

    public UserService(UserDAO userDAO, DoctorAdminDAO doctorDAO, SpecialtyAdminDAO specialtyDAO,
                       ConfigService configService) {
        this.userDAO = userDAO;
        this.doctorDAO = doctorDAO;
        this.specialtyDAO = specialtyDAO;
        this.configService = configService;
    }

    public List<User> search(String keyword, Role role) {
        return userDAO.search(keyword, role);
    }

    /** Tạo tài khoản quản trị viên (bác sĩ được tạo ở DoctorAdminService; bệnh nhân tự đăng ký). */
    public Credentials createAdmin(String fullName, String email, String phone, String password)
            throws ServiceException {
        final String name = AccountRules.validateName(fullName);
        final String[] contact = AccountRules.validateContact(userDAO, email, phone, 0);
        int minLength = configService.getInt(ConfigKeys.PASSWORD_MIN_LENGTH, 8);
        final String rawPassword;
        if (Validator.isBlank(password)) {
            rawPassword = PasswordUtil.randomPassword(10);
        } else {
            AccountRules.validatePassword(password, minLength);
            rawPassword = password;
        }
        TransactionManager.execute(conn -> {
            User u = new User();
            u.setFullName(name);
            u.setEmail(contact[0]);
            u.setPhone(contact[1]);
            u.setPassword(PasswordUtil.hash(rawPassword));
            u.setRole(Role.ADMIN);
            u.setActive(true);
            userDAO.insert(conn, u);
            return null;
        });
        return new Credentials(contact[0] != null ? contact[0] : contact[1], rawPassword);
    }

    /** Cập nhật họ tên, email, SĐT của bệnh nhân/bác sĩ (hồ sơ liên quan được đồng bộ họ tên). */
    public void updateAccount(int targetId, String fullName, String email, String phone) throws ServiceException {
        final String name = AccountRules.validateName(fullName);
        final String[] contact = AccountRules.validateContact(userDAO, email, phone, targetId);
        TransactionManager.execute(conn -> {
            User target = userDAO.findByIdForUpdate(conn, targetId);
            if (target == null) {
                throw new BusinessException("Tài khoản không tồn tại.");
            }
            if (target.getRole() == Role.ADMIN) {
                throw new BusinessException("Thông tin tài khoản quản trị chỉ được sửa ở màn hình \"Thông tin cá nhân\".");
            }
            if (!userDAO.updateProfile(conn, targetId, name, contact[0], contact[1])) {
                throw new BusinessException("Không thể cập nhật tài khoản.");
            }
            userDAO.syncProfileName(conn, targetId, name);
            return null;
        });
    }

    /** Admin tự cập nhật thông tin cá nhân của mình. */
    public void updateOwnProfile(int userId, String fullName, String email, String phone) throws ServiceException {
        final String name = AccountRules.validateName(fullName);
        final String[] contact = AccountRules.validateContact(userDAO, email, phone, userId);
        TransactionManager.execute(conn -> {
            User self = userDAO.findByIdForUpdate(conn, userId);
            if (self == null) {
                throw new BusinessException("Tài khoản không tồn tại.");
            }
            if (!userDAO.updateProfile(conn, userId, name, contact[0], contact[1])) {
                throw new BusinessException("Không thể cập nhật thông tin.");
            }
            return null;
        });
    }

    public User getUser(int userId) {
        return userDAO.findById(userId);
    }

    /** Khóa/mở khóa tài khoản. @return trạng thái hoạt động mới */
    public boolean toggleActive(int actorId, int targetId) throws ServiceException {
        return TransactionManager.execute(conn -> {
            // khóa danh sách admin trước để hai admin không thể khóa nhau cùng lúc
            int activeAdmins = userDAO.countActiveAdminsForUpdate(conn);
            User target = userDAO.findByIdForUpdate(conn, targetId);
            if (target == null) {
                throw new BusinessException("Tài khoản không tồn tại.");
            }
            if (actorId == targetId) {
                throw new BusinessException("Không thể khóa chính tài khoản đang đăng nhập.");
            }
            boolean newState = !target.isActive();
            if (!newState && target.getRole() == Role.ADMIN && activeAdmins <= 1) {
                throw new BusinessException("Không thể khóa quản trị viên duy nhất đang hoạt động.");
            }
            userDAO.updateActive(conn, targetId, newState);
            return newState;
        });
    }

    /** Đặt lại mật khẩu ngẫu nhiên cho bệnh nhân hoặc bác sĩ. Mật khẩu chỉ được trả về một lần để Admin chuyển cho người dùng. */
    public Credentials resetPassword(int actorId, int targetId) throws ServiceException {
        final String rawPassword = PasswordUtil.randomPassword(10);
        final User[] holder = new User[1];
        TransactionManager.execute(conn -> {
            User target = userDAO.findByIdForUpdate(conn, targetId);
            if (target == null) {
                throw new BusinessException("Tài khoản không tồn tại.");
            }
            if (target.getRole() != Role.PATIENT && target.getRole() != Role.DOCTOR) {
                throw new BusinessException("Chỉ được đặt lại mật khẩu cho tài khoản bệnh nhân hoặc bác sĩ.");
            }
            userDAO.updatePassword(conn, targetId, PasswordUtil.hash(rawPassword));
            holder[0] = target;
            return null;
        });
        User t = holder[0];
        return new Credentials(!Validator.isBlank(t.getEmail()) ? t.getEmail() : t.getPhone(), rawPassword);
    }

    /**
     * Đổi vai trò. Quy tắc: không đổi vai trò của chính mình; không làm hệ thống mất admin hoạt động cuối cùng;
     * không đổi khi còn lịch hẹn chưa kết thúc; đổi sang DOCTOR bắt buộc có chuyên khoa và phí khám (tạo/kích hoạt hồ sơ
     * DOCTOR); đổi sang PATIENT tạo hồ sơ PATIENT nếu chưa có; rời vai trò DOCTOR thì hồ sơ DOCTOR bị ngừng hoạt động
     * (giữ nguyên lịch sử khám).
     */
    public void changeRole(int actorId, int targetId, Role newRole, Integer specialtyId, BigDecimal fee)
            throws ServiceException {
        if (newRole == null) {
            throw new ValidationException("Vui lòng chọn vai trò mới.");
        }
        if (newRole == Role.DOCTOR) {
            if (specialtyId == null) {
                throw new ValidationException("Đổi sang vai trò Bác sĩ cần chọn chuyên khoa.");
            }
            if (fee == null || fee.signum() < 0) {
                throw new ValidationException("Phí khám phải là số không âm.");
            }
        }
        TransactionManager.execute(conn -> {
            int activeAdmins = userDAO.countActiveAdminsForUpdate(conn);
            User target = userDAO.findByIdForUpdate(conn, targetId);
            if (target == null) {
                throw new BusinessException("Tài khoản không tồn tại.");
            }
            if (actorId == targetId) {
                throw new BusinessException("Không thể đổi vai trò của chính tài khoản đang đăng nhập.");
            }
            if (target.getRole() == newRole) {
                throw new BusinessException("Tài khoản đã có vai trò này.");
            }
            if (target.getRole() == Role.ADMIN && target.isActive() && activeAdmins <= 1) {
                throw new BusinessException("Không thể đổi vai trò của quản trị viên duy nhất đang hoạt động.");
            }
            if (userDAO.countOpenPatientAppointments(conn, targetId) > 0) {
                throw new BusinessException("Tài khoản còn lịch khám chưa kết thúc với tư cách bệnh nhân; "
                        + "không thể đổi vai trò.");
            }
            DoctorRow existing = doctorDAO.findByUserId(conn, targetId);
            if (existing != null && target.getRole() == Role.DOCTOR && doctorDAO.countOpenAppointments(conn, existing.doctorId) > 0) {
                throw new BusinessException("Bác sĩ còn lịch hẹn chưa kết thúc; hãy hủy/dời hoặc chờ hoàn thành trước.");
            }
            if (existing != null && target.getRole() == Role.DOCTOR) {
                doctorDAO.setActive(conn, existing.doctorId, false); // rời vai trò bác sĩ: ẩn khỏi đặt lịch, giữ lịch sử
            }
            switch (newRole) {
                case DOCTOR:
                    if (!specialtyDAO.isActive(conn, specialtyId)) {
                        throw new BusinessException("Chuyên khoa không tồn tại hoặc đã ngừng hoạt động.");
                    }
                    DoctorInput in = new DoctorInput();
                    in.fullName = target.getFullName();
                    in.specialtyId = specialtyId;
                    in.consultationFee = fee;
                    if (existing == null) {
                        doctorDAO.insert(conn, targetId, in);
                    } else {
                        doctorDAO.update(conn, existing.doctorId, mergeExisting(existing, in));
                        doctorDAO.setActive(conn, existing.doctorId, true);
                    }
                    break;
                case PATIENT:
                    userDAO.ensurePatientProfile(conn, targetId, target.getFullName());
                    break;
                default:
                    break;
            }
            userDAO.updateRole(conn, targetId, newRole);
            return null;
        });
    }

    private static DoctorInput mergeExisting(DoctorRow old, DoctorInput in) {
        in.dob = old.dob;
        in.gender = old.gender;
        in.address = old.address;
        in.qualification = old.qualification;
        in.experience = old.experience;
        in.bio = old.bio;
        return in;
    }
}

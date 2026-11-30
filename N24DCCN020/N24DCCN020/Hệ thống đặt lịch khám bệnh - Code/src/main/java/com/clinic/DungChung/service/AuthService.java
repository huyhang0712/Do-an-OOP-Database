package com.clinic.DungChung.service;

import com.clinic.DungChung.dao.UserDAO;
import com.clinic.DungChung.dao.impl.UserDAOImpl;
import com.clinic.DungChung.exception.BusinessException;
import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.model.User;
import com.clinic.DungChung.util.PasswordUtil;
import com.clinic.DungChung.util.Validator;

/**
 * Nghiệp vụ xác thực: đăng nhập và đổi mật khẩu (theo xử lý login / change_password của báo cáo).
 */
public class AuthService {

    private static final int DEFAULT_PASSWORD_MIN_LENGTH = 8;

    private final UserDAO userDAO;
    private final ConfigService configService;

    public AuthService() {
        this(new UserDAOImpl(), new ConfigService());
    }

    public AuthService(UserDAO userDAO, ConfigService configService) {
        this.userDAO = userDAO;
        this.configService = configService;
    }

    /**
     * Đăng nhập bằng SĐT hoặc Email và mật khẩu.
     *
     * @return User đang hoạt động, đã xóa mật khẩu băm khỏi đối tượng
     */
    public User login(String identifier, String rawPassword) throws ServiceException {
        String id = identifier == null ? "" : identifier.trim();
        if (id.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new ValidationException("Vui lòng nhập SĐT/Email và mật khẩu.");
        }

        User user = Validator.looksLikeEmail(id) ? userDAO.findByEmail(id) : userDAO.findByPhone(id);

        // Không tiết lộ sai tài khoản hay sai mật khẩu
        if (user == null || !PasswordUtil.verify(rawPassword, user.getPassword())) {
            throw new BusinessException("SĐT/Email hoặc mật khẩu không đúng.");
        }
        if (!user.isActive()) {
            throw new BusinessException("Tài khoản đã bị khóa, không thể đăng nhập.");
        }

        user.setPassword(null);
        return user;
    }

    /** Đổi mật khẩu cho người dùng đang đăng nhập. */
    public void changePassword(int userId, String currentPassword, String newPassword, String confirmPassword)
            throws ServiceException {
        if (Validator.isBlank(currentPassword) || Validator.isBlank(newPassword) || Validator.isBlank(confirmPassword)) {
            throw new ValidationException("Vui lòng nhập đầy đủ mật khẩu hiện tại, mật khẩu mới và nhập lại.");
        }
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new BusinessException("Không tìm thấy tài khoản.");
        }
        if (!PasswordUtil.verify(currentPassword, user.getPassword())) {
            throw new BusinessException("Mật khẩu hiện tại không đúng.");
        }
        int minLength = configService.getInt(ConfigKeys.PASSWORD_MIN_LENGTH, DEFAULT_PASSWORD_MIN_LENGTH);
        if (!Validator.isStrongPassword(newPassword, minLength)) {
            throw new ValidationException(Validator.passwordRuleMessage(minLength));
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new ValidationException("Mật khẩu nhập lại không trùng khớp.");
        }
        if (newPassword.equals(currentPassword)) {
            throw new ValidationException("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }
        if (!userDAO.updatePassword(userId, PasswordUtil.hash(newPassword))) {
            throw new BusinessException("Không thể cập nhật mật khẩu, vui lòng thử lại.");
        }
    }
}

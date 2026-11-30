package com.clinic.main.BenhNhan.service;

import com.clinic.DungChung.dao.UserDAO;
import com.clinic.DungChung.dao.impl.UserDAOImpl;
import com.clinic.DungChung.exception.BusinessException;
import com.clinic.DungChung.exception.DataAccessException;
import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.model.Patient;
import com.clinic.DungChung.model.Role;
import com.clinic.DungChung.model.User;
import com.clinic.DungChung.service.ConfigKeys;
import com.clinic.DungChung.service.ConfigService;
import com.clinic.DungChung.util.PasswordUtil;
import com.clinic.DungChung.util.TransactionManager;
import com.clinic.DungChung.util.Validator;
import com.clinic.main.BenhNhan.dao.PatientDAO;
import com.clinic.main.BenhNhan.dao.impl.PatientDAOImpl;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Nghiệp vụ tài khoản bệnh nhân: đăng ký, xem và cập nhật hồ sơ cá nhân.
 * Khôi phục mật khẩu bằng OTP nằm ở {@code PasswordResetService} (dùng chung 3 vai trò).
 */
public class AccountService {

    public static final List<String> GENDERS = Arrays.asList("Nam", "Nữ", "Khác");

    private static final int DEFAULT_PASSWORD_MIN_LENGTH = 8;
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_ADDRESS_LENGTH = 255;

    /** Hồ sơ gồm tài khoản (đã xóa mật khẩu băm) và thông tin bệnh nhân. */
    public static final class Profile {
        private final User user;
        private final Patient patient;

        public Profile(User user, Patient patient) {
            this.user = user;
            this.patient = patient;
        }

        public User getUser() {
            return user;
        }

        public Patient getPatient() {
            return patient;
        }
    }

    private final UserDAO userDAO;
    private final PatientDAO patientDAO;
    private final ConfigService configService;

    public AccountService() {
        this(new UserDAOImpl(), new PatientDAOImpl(), new ConfigService());
    }

    public AccountService(UserDAO userDAO, PatientDAO patientDAO, ConfigService configService) {
        this.userDAO = userDAO;
        this.patientDAO = patientDAO;
        this.configService = configService;
    }

    // ------------------------------------------------------------------ đăng ký

    /** Đăng ký tài khoản bệnh nhân: tạo USER (role patient) và PATIENT trong cùng một transaction. */
    public void register(String identifier, String fullName, LocalDate dob, String gender,
                         String password, String confirmPassword) throws ServiceException {
        String id = identifier == null ? "" : identifier.trim();
        if (id.isEmpty()) {
            throw new ValidationException("Vui lòng nhập số điện thoại hoặc email.");
        }
        if (!Validator.isValidIdentifier(id)) {
            throw new ValidationException("SĐT phải gồm 10 chữ số bắt đầu bằng 0, hoặc email đúng định dạng.");
        }
        validatePersonal(fullName, dob, gender);
        validateNewPassword(password, confirmPassword);

        boolean isEmail = Validator.looksLikeEmail(id);
        if (isEmail ? userDAO.existsByEmail(id) : userDAO.existsByPhone(id)) {
            throw new BusinessException("SĐT/Email này đã được đăng ký, vui lòng nhập lại.");
        }

        final User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(isEmail ? id : null);
        user.setPhone(isEmail ? null : id);
        user.setPassword(PasswordUtil.hash(password));
        user.setRole(Role.PATIENT);
        user.setActive(true);

        final Patient patient = new Patient();
        patient.setFullName(fullName.trim());
        patient.setDob(dob);
        patient.setGender(gender);

        try {
            TransactionManager.execute(conn -> {
                int userId = userDAO.insert(conn, user);
                patient.setUserId(userId);
                patientDAO.insert(conn, patient);
                return null;
            });
        } catch (DataAccessException e) {
            // Hai người đăng ký cùng SĐT/email cùng lúc: kiểm tra trước đều qua, ràng buộc UNIQUE của CSDL chặn người sau
            if (isDuplicateKey(e)) {
                throw new BusinessException("SĐT/Email này đã được đăng ký, vui lòng nhập lại.");
            }
            throw e;
        }
    }

    // ------------------------------------------------------------ khôi phục mật khẩu

    // ---------------------------------------------------------------- hồ sơ cá nhân

    public Profile getProfile(int userId) throws ServiceException {
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new BusinessException("Không tìm thấy tài khoản.");
        }
        user.setPassword(null);
        return new Profile(user, requirePatient(userId));
    }

    /** Hồ sơ bệnh nhân của tài khoản; báo lỗi rõ ràng nếu tài khoản chưa có hồ sơ. */
    public Patient requirePatient(int userId) throws ServiceException {
        Patient patient = patientDAO.findByUserId(userId);
        if (patient == null) {
            throw new BusinessException("Tài khoản chưa có hồ sơ bệnh nhân. Vui lòng liên hệ hotline để được hỗ trợ.");
        }
        return patient;
    }

    public void updateProfile(int userId, String fullName, String email, String phone,
                              LocalDate dob, String gender, String address) throws ServiceException {
        validatePersonal(fullName, dob, gender);
        String mail = email == null ? "" : email.trim();
        String tel = phone == null ? "" : phone.trim();
        if (mail.isEmpty() && tel.isEmpty()) {
            throw new ValidationException("Cần có ít nhất email hoặc số điện thoại để đăng nhập.");
        }
        if (!mail.isEmpty() && !Validator.isEmail(mail)) {
            throw new ValidationException("Email không đúng định dạng.");
        }
        if (!tel.isEmpty() && !Validator.isPhone(tel)) {
            throw new ValidationException("SĐT phải gồm 10 chữ số, bắt đầu bằng 0.");
        }
        if (address != null && address.trim().length() > MAX_ADDRESS_LENGTH) {
            throw new ValidationException("Địa chỉ tối đa " + MAX_ADDRESS_LENGTH + " ký tự.");
        }

        final Patient patient = requirePatient(userId);
        if (!mail.isEmpty()) {
            User other = userDAO.findByEmail(mail);
            if (other != null && other.getUserId() != userId) {
                throw new BusinessException("Email này đã được tài khoản khác sử dụng.");
            }
        }
        if (!tel.isEmpty()) {
            User other = userDAO.findByPhone(tel);
            if (other != null && other.getUserId() != userId) {
                throw new BusinessException("SĐT này đã được tài khoản khác sử dụng.");
            }
        }

        patient.setFullName(fullName.trim());
        patient.setDob(dob);
        patient.setGender(gender);
        patient.setAddress(address);
        final String name = fullName.trim();
        try {
            TransactionManager.execute(conn -> {
                if (!userDAO.updateProfile(conn, userId, name, mail, tel)) {
                    throw new BusinessException("Không tìm thấy tài khoản để cập nhật.");
                }
                patientDAO.update(conn, patient);
                return null;
            });
        } catch (DataAccessException e) {
            if (isDuplicateKey(e)) {
                throw new BusinessException("Email hoặc SĐT này đã được tài khoản khác sử dụng.");
            }
            throw e;
        }
    }

    // ---------------------------------------------------------------------- helpers

    private static boolean isDuplicateKey(Throwable t) {
        for (Throwable c = t; c != null; c = c.getCause()) {
            if (c instanceof SQLIntegrityConstraintViolationException
                    || (c instanceof SQLException && "23000".equals(((SQLException) c).getSQLState()))) {
                return true;
            }
        }
        return false;
    }

    private void validatePersonal(String fullName, LocalDate dob, String gender) throws ValidationException {
        if (Validator.isBlank(fullName)) {
            throw new ValidationException("Vui lòng nhập họ và tên.");
        }
        if (fullName.trim().length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Họ và tên tối đa " + MAX_NAME_LENGTH + " ký tự.");
        }
        if (dob == null) {
            throw new ValidationException("Vui lòng nhập ngày sinh.");
        }
        if (dob.isAfter(LocalDate.now()) || dob.isBefore(LocalDate.now().minusYears(120))) {
            throw new ValidationException("Ngày sinh không hợp lệ.");
        }
        if (gender == null || !GENDERS.contains(gender)) {
            throw new ValidationException("Vui lòng chọn giới tính.");
        }
    }

    private void validateNewPassword(String password, String confirm) throws ValidationException {
        if (Validator.isBlank(password) || Validator.isBlank(confirm)) {
            throw new ValidationException("Vui lòng nhập mật khẩu và nhập lại mật khẩu.");
        }
        int minLength = configService.getInt(ConfigKeys.PASSWORD_MIN_LENGTH, DEFAULT_PASSWORD_MIN_LENGTH);
        if (!Validator.isStrongPassword(password, minLength)) {
            throw new ValidationException(Validator.passwordRuleMessage(minLength));
        }
        if (!password.equals(confirm)) {
            throw new ValidationException("Mật khẩu nhập lại không trùng khớp.");
        }
    }
}

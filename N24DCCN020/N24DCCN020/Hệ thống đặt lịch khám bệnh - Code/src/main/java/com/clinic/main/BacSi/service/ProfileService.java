package com.clinic.main.BacSi.service;

import com.clinic.DungChung.dao.UserDAO;
import com.clinic.DungChung.dao.impl.UserDAOImpl;
import com.clinic.DungChung.exception.BusinessException;
import com.clinic.DungChung.exception.DataAccessException;
import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.model.Doctor;
import com.clinic.DungChung.model.User;
import com.clinic.DungChung.util.TransactionManager;
import com.clinic.DungChung.util.Validator;
import com.clinic.main.BacSi.dao.DoctorDAO;
import com.clinic.main.BacSi.dao.impl.DoctorDAOImpl;
import com.clinic.main.BacSi.model.DoctorProfile;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Hồ sơ cá nhân của bác sĩ: xem và cập nhật thông tin cá nhân. Chuyên khoa, trình độ và kinh nghiệm do quản trị viên
 * quản lý nên bác sĩ chỉ xem. Mọi nghiệp vụ khác của bác sĩ lấy doctor_id qua {@link #requireDoctor(int)}.
 */
public class ProfileService {

    public static final List<String> GENDERS = Arrays.asList("Nam", "Nữ", "Khác");

    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_ADDRESS_LENGTH = 255;

    /** Hồ sơ gồm tài khoản (đã xóa mật khẩu băm) và thông tin bác sĩ. */
    public static final class Profile {
        private final User user;
        private final DoctorProfile doctor;

        public Profile(User user, DoctorProfile doctor) {
            this.user = user;
            this.doctor = doctor;
        }

        public User getUser() {
            return user;
        }

        public DoctorProfile getDoctor() {
            return doctor;
        }
    }

    private final UserDAO userDAO;
    private final DoctorDAO doctorDAO;

    public ProfileService() {
        this(new UserDAOImpl(), new DoctorDAOImpl());
    }

    public ProfileService(UserDAO userDAO, DoctorDAO doctorDAO) {
        this.userDAO = userDAO;
        this.doctorDAO = doctorDAO;
    }

    /** Hồ sơ bác sĩ đang hoạt động của tài khoản; báo lỗi rõ ràng nếu tài khoản chưa liên kết hồ sơ bác sĩ. */
    public DoctorProfile requireDoctor(int userId) throws ServiceException {
        DoctorProfile profile = doctorDAO.findProfileByUserId(userId);
        if (profile == null) {
            throw new BusinessException("Tài khoản chưa liên kết với hồ sơ bác sĩ đang hoạt động. "
                    + "Vui lòng liên hệ quản trị viên để được hỗ trợ.");
        }
        return profile;
    }

    public Profile getProfile(int userId) throws ServiceException {
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new BusinessException("Không tìm thấy tài khoản.");
        }
        user.setPassword(null);
        return new Profile(user, requireDoctor(userId));
    }

    public void updateProfile(int userId, String fullName, String email, String phone,
                              LocalDate dob, String gender, String address) throws ServiceException {
        if (Validator.isBlank(fullName)) {
            throw new ValidationException("Vui lòng nhập họ và tên.");
        }
        if (fullName.trim().length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Họ và tên tối đa " + MAX_NAME_LENGTH + " ký tự.");
        }
        if (dob == null || dob.isAfter(LocalDate.now()) || dob.isBefore(LocalDate.now().minusYears(120))) {
            throw new ValidationException("Ngày sinh không hợp lệ.");
        }
        if (gender == null || !GENDERS.contains(gender)) {
            throw new ValidationException("Vui lòng chọn giới tính.");
        }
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

        final Doctor doctor = requireDoctor(userId).getDoctor();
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

        final String name = fullName.trim();
        doctor.setFullName(name);
        doctor.setDob(dob);
        doctor.setGender(gender);
        doctor.setAddress(address);
        try {
            TransactionManager.execute(conn -> {
                if (!userDAO.updateProfile(conn, userId, name, mail, tel)) {
                    throw new BusinessException("Không tìm thấy tài khoản để cập nhật.");
                }
                if (!doctorDAO.updateProfile(conn, doctor)) {
                    throw new BusinessException("Không cập nhật được hồ sơ bác sĩ.");
                }
                return null;
            });
        } catch (DataAccessException e) {
            if (isDuplicateKey(e)) {
                throw new BusinessException("Email hoặc SĐT này đã được tài khoản khác sử dụng.");
            }
            throw e;
        }
    }

    private static boolean isDuplicateKey(Throwable t) {
        for (Throwable c = t; c != null; c = c.getCause()) {
            if (c instanceof SQLIntegrityConstraintViolationException
                    || (c instanceof SQLException && "23000".equals(((SQLException) c).getSQLState()))) {
                return true;
            }
        }
        return false;
    }
}

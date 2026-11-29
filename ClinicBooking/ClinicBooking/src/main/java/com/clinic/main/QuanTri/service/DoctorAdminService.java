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
import java.time.LocalDate;
import java.util.List;

/**
 * Quản lý bác sĩ: tạo tài khoản + hồ sơ bác sĩ trong MỘT transaction, cập nhật thông tin chuyên môn,
 * phân công chuyên khoa và bật/tắt trạng thái hoạt động chuyên môn.
 */
public class DoctorAdminService {
    private static final BigDecimal MAX_FEE = new BigDecimal("1000000000");
    private static final String[] GENDERS = {"Nam", "Nữ", "Khác"};

    private final UserDAO userDAO;
    private final DoctorAdminDAO doctorDAO;
    private final SpecialtyAdminDAO specialtyDAO;
    private final ConfigService configService;

    public DoctorAdminService() {
        this(new UserDAOImpl(), new DoctorAdminDAOImpl(), new SpecialtyAdminDAOImpl(), new ConfigService());
    }

    public DoctorAdminService(UserDAO userDAO, DoctorAdminDAO doctorDAO, SpecialtyAdminDAO specialtyDAO,
                              ConfigService configService) {
        this.userDAO = userDAO;
        this.doctorDAO = doctorDAO;
        this.specialtyDAO = specialtyDAO;
        this.configService = configService;
    }

    public List<DoctorRow> search(String keyword, Integer specialtyId) {
        return doctorDAO.search(keyword, specialtyId);
    }

    public int countOpenAppointments(int doctorId) {
        return TransactionHelper.openAppointments(doctorDAO, doctorId);
    }

    /** Tạo tài khoản bác sĩ + hồ sơ DOCTOR. Lỗi một trong hai thì rollback cả hai. */
    public Credentials createDoctor(DoctorInput in) throws ServiceException {
        validateProfile(in);
        final String[] contact = AccountRules.validateContact(userDAO, in.email, in.phone, 0);
        int minLength = configService.getInt(ConfigKeys.PASSWORD_MIN_LENGTH, 8);
        final String rawPassword;
        if (Validator.isBlank(in.password)) {
            rawPassword = PasswordUtil.randomPassword(10);
        } else {
            AccountRules.validatePassword(in.password, minLength);
            rawPassword = in.password;
        }
        TransactionManager.execute(conn -> {
            if (!specialtyDAO.isActive(conn, in.specialtyId)) {
                throw new BusinessException("Chuyên khoa không tồn tại hoặc đã ngừng hoạt động.");
            }
            User u = new User();
            u.setFullName(in.fullName);
            u.setEmail(contact[0]);
            u.setPhone(contact[1]);
            u.setPassword(PasswordUtil.hash(rawPassword));
            u.setRole(Role.DOCTOR);
            u.setActive(true);
            int userId = userDAO.insert(conn, u);
            if (userId <= 0) {
                throw new BusinessException("Không thể tạo tài khoản bác sĩ.");
            }
            if (doctorDAO.insert(conn, userId, in) <= 0) {
                throw new BusinessException("Không thể tạo hồ sơ bác sĩ.");
            }
            return null;
        });
        return new Credentials(contact[0] != null ? contact[0] : contact[1], rawPassword);
    }

    /** Cập nhật thông tin chuyên môn, chuyên khoa, phí khám và thông tin liên hệ của bác sĩ. */
    public void updateDoctor(int doctorId, DoctorInput in) throws ServiceException {
        validateProfile(in);
        DoctorRow current = doctorDAO.findById(doctorId);
        if (current == null) {
            throw new BusinessException("Bác sĩ không tồn tại.");
        }
        final String[] contact = current.userId == null ? new String[]{null, null}
                : AccountRules.validateContact(userDAO, in.email, in.phone, current.userId);
        TransactionManager.execute(conn -> {
            if (!specialtyDAO.isActive(conn, in.specialtyId) && in.specialtyId != current.specialtyId) {
                throw new BusinessException("Chuyên khoa không tồn tại hoặc đã ngừng hoạt động.");
            }
            if (!doctorDAO.update(conn, doctorId, in)) {
                throw new BusinessException("Không thể cập nhật hồ sơ bác sĩ.");
            }
            if (current.userId != null) {
                if (!userDAO.updateProfile(conn, current.userId, in.fullName, contact[0], contact[1])) {
                    throw new BusinessException("Không thể cập nhật tài khoản bác sĩ.");
                }
            }
            return null;
        });
    }

    /** Bật/tắt hoạt động chuyên môn. Bác sĩ ngừng hoạt động không hiển thị khi bệnh nhân đặt lịch. @return trạng thái mới */
    public boolean toggleActive(int doctorId) throws ServiceException {
        return TransactionManager.execute(conn -> {
            DoctorRow d = doctorDAO.findById(doctorId);
            if (d == null) {
                throw new BusinessException("Bác sĩ không tồn tại.");
            }
            boolean newState = !d.doctorActive;
            doctorDAO.setActive(conn, doctorId, newState);
            return newState;
        });
    }

    private void validateProfile(DoctorInput in) throws ValidationException {
        in.fullName = AccountRules.validateName(in.fullName);
        if (in.specialtyId == null) {
            throw new ValidationException("Vui lòng chọn chuyên khoa.");
        }
        if (in.consultationFee == null || in.consultationFee.signum() < 0) {
            throw new ValidationException("Phí khám phải là số không âm.");
        }
        if (in.consultationFee.compareTo(MAX_FEE) > 0) {
            throw new ValidationException("Phí khám quá lớn (tối đa 1.000.000.000 đ).");
        }
        if (in.experience != null && (in.experience < 0 || in.experience > 60)) {
            throw new ValidationException("Số năm kinh nghiệm phải từ 0 đến 60.");
        }
        if (in.dob != null && (in.dob.isAfter(LocalDate.now().minusYears(18)) || in.dob.isBefore(LocalDate.now().minusYears(100)))) {
            throw new ValidationException("Ngày sinh không hợp lệ (bác sĩ phải từ 18 tuổi).");
        }
        if (!Validator.isBlank(in.gender)) {
            boolean ok = false;
            for (String g : GENDERS) {
                ok |= g.equals(in.gender);
            }
            if (!ok) {
                throw new ValidationException("Giới tính không hợp lệ.");
            }
        } else {
            in.gender = null;
        }
        in.qualification = limit(in.qualification, 150, "Trình độ chuyên môn");
        in.address = limit(in.address, 255, "Địa chỉ");
        in.bio = limit(in.bio, 2000, "Giới thiệu");
    }

    private static String limit(String s, int max, String label) throws ValidationException {
        String v = Validator.isBlank(s) ? null : s.trim();
        if (v != null && v.length() > max) {
            throw new ValidationException(label + " tối đa " + max + " ký tự.");
        }
        return v;
    }

    /** Tiện ích nhỏ để đếm lịch mở bằng một kết nối riêng (không cần transaction). */
    private static final class TransactionHelper {
        static int openAppointments(DoctorAdminDAO dao, int doctorId) {
            try (java.sql.Connection conn = com.clinic.DungChung.util.DBConnection.getConnection()) {
                return dao.countOpenAppointments(conn, doctorId);
            } catch (java.sql.SQLException e) {
                throw new com.clinic.DungChung.exception.DataAccessException("Không đọc được số lịch hẹn: " + e.getMessage(), e);
            }
        }
    }
}

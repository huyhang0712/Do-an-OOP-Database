package com.clinic.main.QuanTri.service;

import com.clinic.DungChung.dao.UserDAO;
import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.util.Validator;

/** Quy tắc kiểm tra dữ liệu tài khoản dùng chung cho các service của Admin. */
final class AccountRules {
    private AccountRules() {
    }

    static String validateName(String fullName) throws ValidationException {
        String name = fullName == null ? "" : fullName.trim().replaceAll("\\s+", " ");
        if (name.isEmpty()) {
            throw new ValidationException("Vui lòng nhập họ tên.");
        }
        if (name.length() > 100) {
            throw new ValidationException("Họ tên tối đa 100 ký tự.");
        }
        return name;
    }

    /** Kiểm tra email/SĐT: cần ít nhất một trong hai, đúng định dạng và không trùng tài khoản khác. @return {email, phone} đã chuẩn hóa (null nếu để trống) */
    static String[] validateContact(UserDAO userDAO, String email, String phone, int excludeUserId)
            throws ValidationException {
        String mail = Validator.isBlank(email) ? null : email.trim();
        String tel = Validator.isBlank(phone) ? null : phone.trim();
        if (mail == null && tel == null) {
            throw new ValidationException("Vui lòng nhập email hoặc số điện thoại (ít nhất một trong hai).");
        }
        if (mail != null) {
            if (!Validator.isEmail(mail) || mail.length() > 100) {
                throw new ValidationException("Email không đúng định dạng.");
            }
            if (userDAO.existsByEmailExcluding(mail, excludeUserId)) {
                throw new ValidationException("Email này đã được sử dụng bởi tài khoản khác.");
            }
        }
        if (tel != null) {
            if (!Validator.isPhone(tel)) {
                throw new ValidationException("Số điện thoại không hợp lệ (10 chữ số, bắt đầu bằng 0).");
            }
            if (userDAO.existsByPhoneExcluding(tel, excludeUserId)) {
                throw new ValidationException("Số điện thoại này đã được sử dụng bởi tài khoản khác.");
            }
        }
        return new String[]{mail, tel};
    }

    static void validatePassword(String password, int minLength) throws ValidationException {
        if (!Validator.isStrongPassword(password, minLength)) {
            throw new ValidationException(Validator.passwordRuleMessage(minLength));
        }
    }
}

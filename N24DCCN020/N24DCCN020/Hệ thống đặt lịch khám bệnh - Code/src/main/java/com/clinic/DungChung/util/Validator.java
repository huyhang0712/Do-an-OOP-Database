package com.clinic.DungChung.util;

import java.util.regex.Pattern;

/**
 * Các hàm kiểm tra dữ liệu đầu vào dùng chung.
 */
public final class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    /** SĐT: 10 chữ số, bắt đầu bằng 0 (theo báo cáo). */
    private static final Pattern PHONE = Pattern.compile("^0\\d{9}$");

    private Validator() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isEmail(String s) {
        return s != null && EMAIL.matcher(s.trim()).matches();
    }

    public static boolean isPhone(String s) {
        return s != null && PHONE.matcher(s.trim()).matches();
    }

    /** Chuỗi chứa '@' được hiểu là email, ngược lại là SĐT (quy ước của báo cáo). */
    public static boolean looksLikeEmail(String identifier) {
        return identifier != null && identifier.contains("@");
    }

    /** Định danh hợp lệ: đúng định dạng email hoặc SĐT. */
    public static boolean isValidIdentifier(String identifier) {
        return looksLikeEmail(identifier) ? isEmail(identifier) : isPhone(identifier);
    }

    /** Mật khẩu đủ độ dài tối thiểu, có chữ hoa, chữ thường và chữ số. */
    public static boolean isStrongPassword(String password, int minLength) {
        if (password == null || password.length() < minLength) {
            return false;
        }
        boolean upper = false;
        boolean lower = false;
        boolean digit = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                upper = true;
            } else if (Character.isLowerCase(c)) {
                lower = true;
            } else if (Character.isDigit(c)) {
                digit = true;
            }
        }
        return upper && lower && digit;
    }

    public static String passwordRuleMessage(int minLength) {
        return "Mật khẩu tối thiểu " + minLength + " ký tự, gồm chữ hoa, chữ thường và chữ số.";
    }
}

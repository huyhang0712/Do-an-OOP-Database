package com.clinic.main.QuanTri.controller;

import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.util.Validator;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.QuanTri.model.Credentials;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import java.awt.Component;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Tiện ích dùng chung cho các controller/màn hình Admin. */
final class AdminUi {
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private AdminUi() {
    }

    /** Đọc số tiền, chấp nhận dấu chấm/phẩy ngăn cách hàng nghìn ("150.000" hoặc "150,000"). */
    static BigDecimal parseMoney(String text, String label) throws ValidationException {
        String s = text == null ? "" : text.trim().replaceAll("[\\s.,đ₫]", "");
        if (s.isEmpty()) {
            throw new ValidationException("Vui lòng nhập " + label.toLowerCase() + ".");
        }
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " phải là số (ví dụ 150000).");
        }
    }

    /** Ngày không bắt buộc, định dạng dd/MM/yyyy; để trống trả về null. */
    static LocalDate parseOptionalDate(String text, String label) throws ValidationException {
        if (Validator.isBlank(text)) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), DATE);
        } catch (DateTimeParseException e) {
            throw new ValidationException(label + " phải có dạng dd/MM/yyyy.");
        }
    }

    static Integer parseOptionalInt(String text, String label) throws ValidationException {
        if (Validator.isBlank(text)) {
            return null;
        }
        try {
            return Integer.valueOf(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " phải là số nguyên.");
        }
    }

    static JTextField field(String initial, int columns) {
        JTextField tf = Theme.textField(columns);
        if (initial != null) {
            tf.setText(initial);
        }
        return tf;
    }

    static JScrollPane area(JTextArea ta, int rows) {
        ta.setRows(rows);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setFont(Theme.FONT_BASE);
        JScrollPane sp = new JScrollPane(ta);
        sp.setBorder(javax.swing.BorderFactory.createLineBorder(Theme.BORDER));
        return sp;
    }

    static <T> void select(JComboBox<com.clinic.DungChung.view.component.Choice<T>> combo, Object value) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Object v = combo.getItemAt(i).getValue();
            if (v == null ? value == null : v.equals(value)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    /** Hiển thị thông tin đăng nhập vừa cấp; mật khẩu chọn/sao chép được và chỉ hiện một lần. */
    static void showCredentials(Component parent, String title, Credentials c) {
        JTextField tf = new JTextField(c.password);
        tf.setEditable(false);
        tf.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.BOLD, 16));
        Object[] message = {
                "Tài khoản đăng nhập: " + c.login,
                "Mật khẩu tạm thời (chỉ hiển thị một lần, hãy sao chép):",
                tf,
                "Hãy chuyển thông tin này cho người dùng trực tiếp (hệ thống không gửi email).",
                "Người dùng nên đổi mật khẩu sau khi đăng nhập."};
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
}

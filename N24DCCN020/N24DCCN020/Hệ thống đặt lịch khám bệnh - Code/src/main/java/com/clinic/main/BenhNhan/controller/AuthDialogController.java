package com.clinic.main.BenhNhan.controller;

import com.clinic.DungChung.util.Async;
import com.clinic.main.BenhNhan.service.AccountService;
import com.clinic.main.BenhNhan.view.RegisterDialog;

import javax.swing.JOptionPane;
import java.awt.Window;

/**
 * Mở và điều khiển các hộp thoại Đăng ký và Quên mật khẩu từ màn hình đăng nhập.
 */
public final class AuthDialogController {

    private AuthDialogController() {
    }

    public static void openRegister(Window owner, AccountService service) {
        final RegisterDialog dialog = new RegisterDialog(owner);
        dialog.getRegisterButton().addActionListener(e -> {
            dialog.setError(null);
            dialog.setBusy(true);
            Async.run(() -> {
                service.register(dialog.getIdentifier(), dialog.getFullName(), dialog.getDob(),
                        dialog.getGender(), dialog.getPassword(), dialog.getConfirm());
                return Boolean.TRUE;
            }, ok -> {
                dialog.setBusy(false);
                JOptionPane.showMessageDialog(dialog, "Đăng ký thành công! Vui lòng đăng nhập.",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose(); // quay về màn hình đăng nhập
            }, message -> {
                dialog.setBusy(false);
                dialog.setError(message);
            });
        });
        dialog.setVisible(true);
    }

    /**
     * Quên mật khẩu: hệ thống không gửi email/OTP. Quản trị viên đặt lại mật khẩu cho bệnh nhân và bác sĩ
     * (màn hình Quản lý tài khoản); người dùng nhận mật khẩu mới trực tiếp từ phòng khám.
     */
    public static void openForgotPassword(Window owner) {
        JOptionPane.showMessageDialog(owner,
                "Để lấy lại mật khẩu, vui lòng liên hệ quản trị viên của phòng khám.\n"
                        + "Quản trị viên sẽ đặt lại mật khẩu cho bạn và cung cấp mật khẩu mới.\n"
                        + "Sau khi đăng nhập, hãy đổi mật khẩu trong mục \"Thông tin cá nhân\".",
                "Quên mật khẩu", JOptionPane.INFORMATION_MESSAGE);
    }
}

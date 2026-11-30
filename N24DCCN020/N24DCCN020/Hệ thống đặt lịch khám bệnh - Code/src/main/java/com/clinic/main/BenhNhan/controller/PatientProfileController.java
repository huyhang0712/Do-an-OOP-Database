package com.clinic.main.BenhNhan.controller;

import com.clinic.DungChung.controller.AppNavigator;
import com.clinic.DungChung.model.User;
import com.clinic.DungChung.service.AuthService;
import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.util.Async;
import com.clinic.main.BenhNhan.service.AccountService;
import com.clinic.main.BenhNhan.view.PatientProfilePanel;

/**
 * Điều khiển màn hình hồ sơ cá nhân: nạp, lưu thông tin và đổi mật khẩu.
 */
public class PatientProfileController {

    private final PatientProfilePanel view;
    private final AccountService accountService;
    private final AuthService authService;

    public PatientProfileController(PatientProfilePanel view, AccountService accountService, AuthService authService) {
        this.view = view;
        this.accountService = accountService;
        this.authService = authService;
        view.setOnShowListener(this::reload);
        view.getSaveButton().addActionListener(e -> save());
        view.getChangePasswordButton().addActionListener(e -> changePassword());
    }

    private int userId() {
        return SessionManager.getInstance().getCurrentUser().getUserId();
    }

    private void reload() {
        view.clearPasswords();
        final int userId = userId();
        Async.run(() -> accountService.getProfile(userId), p -> view.fill(
                p.getPatient().getFullName(), p.getPatient().getDob(), p.getPatient().getGender(),
                p.getPatient().getAddress(), p.getUser().getEmail(), p.getUser().getPhone()), view::showError);
    }

    private void save() {
        final int userId = userId();
        final String name = view.getName();
        final String email = view.getEmail();
        final String phone = view.getPhone();
        Async.run(() -> {
            accountService.updateProfile(userId, name, email, phone, view.getDob(), view.getGender(), view.getAddress());
            return Boolean.TRUE;
        }, ok -> {
            User current = SessionManager.getInstance().getCurrentUser();
            if (current != null) {
                current.setFullName(name.trim());
                AppNavigator.refreshUserInfo();
            }
            view.showInfo("Cập nhật hồ sơ thành công.");
        }, view::showError);
    }

    private void changePassword() {
        final int userId = userId();
        final String oldPass = view.getOldPassword();
        final String newPass = view.getNewPassword();
        final String confirm = view.getConfirmPassword();
        if (!view.confirm("Xác nhận đổi mật khẩu?", "Đổi mật khẩu")) {
            return;
        }
        Async.run(() -> {
            authService.changePassword(userId, oldPass, newPass, confirm);
            return Boolean.TRUE;
        }, ok -> {
            view.clearPasswords();
            view.showInfo("Đổi mật khẩu thành công.");
        }, view::showError);
    }
}

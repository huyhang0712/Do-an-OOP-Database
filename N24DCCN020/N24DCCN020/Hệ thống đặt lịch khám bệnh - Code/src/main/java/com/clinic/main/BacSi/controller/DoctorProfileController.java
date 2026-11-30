package com.clinic.main.BacSi.controller;

import com.clinic.DungChung.controller.AppNavigator;
import com.clinic.DungChung.model.User;
import com.clinic.DungChung.service.AuthService;
import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.util.Async;
import com.clinic.main.BacSi.service.ProfileService;
import com.clinic.main.BacSi.view.DoctorProfilePanel;

/**
 * Điều khiển màn hình thông tin cá nhân của bác sĩ: nạp, lưu thông tin và đổi mật khẩu.
 */
public class DoctorProfileController {

    private final DoctorProfilePanel view;
    private final ProfileService profileService;
    private final AuthService authService;

    public DoctorProfileController(DoctorProfilePanel view, ProfileService profileService, AuthService authService) {
        this.view = view;
        this.profileService = profileService;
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
        Async.run(() -> profileService.getProfile(userId), p -> view.fill(p.getDoctor(), p.getUser()), view::showError);
    }

    private void save() {
        final int userId = userId();
        final String name = view.getName();
        final String email = view.getEmail();
        final String phone = view.getPhone();
        Async.run(() -> {
            profileService.updateProfile(userId, name, email, phone, view.getDob(), view.getGender(), view.getAddress());
            return Boolean.TRUE;
        }, ok -> {
            User current = SessionManager.getInstance().getCurrentUser();
            if (current != null) {
                current.setFullName(name.trim());
                AppNavigator.refreshUserInfo();
            }
            view.showInfo("Cập nhật thông tin cá nhân thành công.");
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

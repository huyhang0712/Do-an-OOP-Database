package com.clinic.main.QuanTri.controller;

import com.clinic.DungChung.model.User;
import com.clinic.DungChung.service.AuthService;
import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.util.Async;
import com.clinic.main.QuanTri.service.UserService;
import com.clinic.main.QuanTri.view.AdminProfilePanel;

/** Admin xem/sửa thông tin cá nhân và đổi mật khẩu của chính mình. */
public class AdminProfileController {
    private final AdminProfilePanel view;
    private final UserService userService;
    private final AuthService authService;

    public AdminProfileController(AdminProfilePanel view, UserService userService, AuthService authService) {
        this.view = view;
        this.userService = userService;
        this.authService = authService;
        view.setOnShowListener(this::load);
        view.getSaveButton().addActionListener(e -> save());
        view.getChangeButton().addActionListener(e -> changePassword());
    }

    private int userId() {
        return SessionManager.getInstance().getCurrentUser().getUserId();
    }

    private void load() {
        final int id = userId();
        Async.run(() -> userService.getUser(id), u -> view.setProfile(u.getFullName(), u.getEmail(), u.getPhone()),
                view::showError);
    }

    private void save() {
        final int id = userId();
        final String name = view.getName_(), email = view.getEmail(), phone = view.getPhone();
        Async.run(() -> {
            userService.updateOwnProfile(id, name, email, phone);
            return Boolean.TRUE;
        }, ok -> {
            User cur = SessionManager.getInstance().getCurrentUser();
            cur.setFullName(name.trim().replaceAll("\\s+", " "));
            view.showInfo("Đã cập nhật thông tin cá nhân.");
            load();
        }, view::showError);
    }

    private void changePassword() {
        final int id = userId();
        final String old = view.getOld(), neu = view.getNew(), confirm = view.getConfirmPassword();
        Async.run(() -> {
            authService.changePassword(id, old, neu, confirm);
            return Boolean.TRUE;
        }, ok -> {
            view.clearPasswords();
            view.showInfo("Đổi mật khẩu thành công.");
        }, view::showError);
    }
}

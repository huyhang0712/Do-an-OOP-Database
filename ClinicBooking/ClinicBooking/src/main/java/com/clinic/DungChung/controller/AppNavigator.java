package com.clinic.DungChung.controller;

import com.clinic.DungChung.model.User;
import com.clinic.DungChung.service.AuthService;
import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.view.LoginView;
import com.clinic.DungChung.view.MainFrame;

/**
 * Điều hướng giữa màn hình đăng nhập và cửa sổ chính. Mọi hàm phải gọi trên Event Dispatch Thread.
 */
public final class AppNavigator {

    private static LoginView loginView;
    private static MainFrame mainFrame;

    private AppNavigator() {
    }

    public static void showLogin() {
        disposeMain();
        loginView = new LoginView();
        new LoginController(loginView, new AuthService());
        loginView.setVisible(true);
        loginView.focusIdentifier();
    }

    public static void showMain() {
        disposeLogin();
        mainFrame = new MainFrame();
        new MainController(mainFrame).init();
        mainFrame.setVisible(true);
    }

    /** Cập nhật họ tên/vai trò hiển thị ở thanh bên sau khi người dùng sửa hồ sơ. */
    public static void refreshUserInfo() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (mainFrame != null && user != null) {
            mainFrame.setUserInfo(user.getFullName(), user.getRole().getDisplayName());
        }
    }

    private static void disposeLogin() {
        if (loginView != null) {
            loginView.dispose();
            loginView = null;
        }
    }

    private static void disposeMain() {
        if (mainFrame != null) {
            mainFrame.dispose();
            mainFrame = null;
        }
    }
}

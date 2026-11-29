package com.clinic.DungChung.session;

import com.clinic.DungChung.model.Role;
import com.clinic.DungChung.model.User;

/**
 * Lưu người dùng đang đăng nhập (singleton). Đối tượng User được lưu đã xóa mật khẩu băm.
 */
public final class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();

    private User currentUser;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public synchronized void login(User user) {
        this.currentUser = user;
    }

    public synchronized void logout() {
        this.currentUser = null;
    }

    public synchronized User getCurrentUser() {
        return currentUser;
    }

    public synchronized boolean isLoggedIn() {
        return currentUser != null;
    }

    public synchronized boolean hasRole(Role role) {
        return currentUser != null && currentUser.getRole() == role;
    }
}

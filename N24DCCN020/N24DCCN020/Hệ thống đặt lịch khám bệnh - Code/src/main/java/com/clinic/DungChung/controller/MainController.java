package com.clinic.DungChung.controller;

import com.clinic.DungChung.model.User;
import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.view.MainFrame;
import com.clinic.DungChung.view.component.MenuItem;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Điều khiển cửa sổ chính: dựng menu theo vai trò, chuyển giữa các chức năng và đăng xuất.
 */
public class MainController {

    private final MainFrame view;
    private final Map<String, MenuItem> menuByKey = new HashMap<>();

    public MainController(MainFrame view) {
        this.view = view;
    }

    public void init() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            AppNavigator.showLogin();
            return;
        }
        view.setUserInfo(user.getFullName(), user.getRole().getDisplayName());

        List<MenuItem> items = MenuFactory.forRole(user.getRole());
        for (MenuItem item : items) {
            menuByKey.put(item.getKey(), item);
        }
        view.setMenuItems(items);
        view.setOnMenuSelected(this::navigate);
        view.setOnLogout(this::logout);

        if (!items.isEmpty()) {
            navigate(items.get(0).getKey());
        }
    }

    /** Mở chức năng theo khóa menu; panel chỉ được tạo ở lần mở đầu tiên. */
    public void navigate(String key) {
        MenuItem item = menuByKey.get(key);
        if (item == null) {
            return;
        }
        if (!view.hasContent(key)) {
            view.addContent(key, PanelFactory.create(item));
        }
        view.showContent(key);
    }

    private void logout() {
        if (view.confirm("Bạn có chắc muốn đăng xuất?", "Đăng xuất")) {
            SessionManager.getInstance().logout();
            AppNavigator.showLogin();
        }
    }
}

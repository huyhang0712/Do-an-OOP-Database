package com.clinic.DungChung.view.component;

/**
 * Một mục trên thanh menu bên trái: khóa định danh và tiêu đề hiển thị.
 */
public final class MenuItem {

    private final String key;
    private final String title;

    public MenuItem(String key, String title) {
        this.key = key;
        this.title = title;
    }

    public String getKey() {
        return key;
    }

    public String getTitle() {
        return title;
    }
}

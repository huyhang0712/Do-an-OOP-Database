package com.clinic.DungChung.view.component;

import javax.swing.JOptionPane;

/**
 * Màn hình chức năng tự nạp lại dữ liệu mỗi khi được mở (MainFrame gọi onShow) và có sẵn các hộp thoại thông báo.
 * Controller đăng ký hàm nạp dữ liệu qua setOnShowListener.
 */
public abstract class ReloadablePanel extends ContentPanel {

    private static final long serialVersionUID = 1L;

    private Runnable onShowListener;

    protected ReloadablePanel(String title) {
        super(title);
    }

    public void setOnShowListener(Runnable listener) {
        this.onShowListener = listener;
    }

    @Override
    public void onShow() {
        if (onShowListener != null) {
            onShowListener.run();
        }
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.WARNING_MESSAGE);
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public boolean confirm(String message, String title) {
        return JOptionPane.showConfirmDialog(this, message, title, JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}

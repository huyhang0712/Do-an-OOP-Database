package com.clinic;

import com.clinic.DungChung.controller.ConnectionSettingsController;
import com.clinic.DungChung.view.theme.Theme;

import javax.swing.SwingUtilities;

/**
 * Điểm khởi động ứng dụng.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            ConnectionSettingsController.startApplication();
        });
    }
}

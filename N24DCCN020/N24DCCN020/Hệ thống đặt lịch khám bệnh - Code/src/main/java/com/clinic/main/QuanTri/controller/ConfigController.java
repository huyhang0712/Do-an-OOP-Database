package com.clinic.main.QuanTri.controller;

import com.clinic.DungChung.util.Async;
import com.clinic.main.QuanTri.service.ConfigAdminService;
import com.clinic.main.QuanTri.view.ConfigPanel;

import javax.swing.JOptionPane;
import java.util.Map;

/** Nạp và lưu cấu hình hệ thống, có kiểm tra dữ liệu và xác nhận trước khi lưu. */
public class ConfigController {
    private final ConfigPanel view;
    private final ConfigAdminService service;
    private Map<String, String> original;

    public ConfigController(ConfigPanel view, ConfigAdminService service) {
        this.view = view;
        this.service = service;
        view.setOnShowListener(this::load);
        view.getReloadButton().addActionListener(e -> load());
        view.getSaveButton().addActionListener(e -> save());
    }

    private void load() {
        Async.run(service::load, values -> {
            original = values;
            view.setValues(values);
        }, view::showError);
    }

    private void save() {
        final Map<String, String> values = view.getValues();
        Async.run(() -> {
            service.validate(values);
            return service.countSchedulesOutside(values);
        }, outside -> {
            StringBuilder msg = new StringBuilder("Lưu các thay đổi cấu hình?\nThay đổi có hiệu lực ngay cho các thao tác mới.");
            int changed = 0;
            for (Map.Entry<String, String> e : values.entrySet()) {
                String old = original == null ? null : original.get(e.getKey());
                if (old != null && !old.equals(e.getValue())) {
                    changed++;
                }
            }
            if (changed == 0) {
                view.showInfo("Không có thay đổi nào để lưu.");
                return;
            }
            if (outside > 0) {
                msg.append("\n\nCẢNH BÁO: hiện có ").append(outside)
                        .append(" ca làm việc (từ hôm nay trở đi) nằm ngoài khung giờ mới. Các ca này được giữ nguyên.");
            }
            if (JOptionPane.showConfirmDialog(view, msg.toString(), "Xác nhận", JOptionPane.YES_NO_OPTION)
                    != JOptionPane.YES_OPTION) {
                return;
            }
            Async.run(() -> {
                service.save(values);
                return Boolean.TRUE;
            }, ok -> {
                view.showInfo("Đã lưu cấu hình hệ thống.");
                load();
            }, view::showError);
        }, view::showError);
    }
}

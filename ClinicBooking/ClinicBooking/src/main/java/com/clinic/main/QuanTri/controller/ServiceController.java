package com.clinic.main.QuanTri.controller;

import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.util.Async;
import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.FormDialog;
import com.clinic.DungChung.view.component.ListScreenPanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.QuanTri.model.ServiceRow;
import com.clinic.main.QuanTri.service.CatalogAdminService;

import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Window;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Quản lý dịch vụ và giá khám: tìm kiếm, thêm, sửa (kể cả giá), vô hiệu hóa/kích hoạt. */
public class ServiceController {
    private final ListScreenPanel view;
    private final CatalogAdminService service;
    private List<ServiceRow> rows = new ArrayList<>();

    public ServiceController(ListScreenPanel view, CatalogAdminService service) {
        this.view = view;
        this.service = service;
        RoundedButton add = Theme.primaryButton("Thêm dịch vụ");
        RoundedButton edit = Theme.secondaryButton("Sửa / đổi giá");
        RoundedButton toggle = Theme.dangerButton("Vô hiệu hóa / Kích hoạt");
        view.addAction(add);
        view.addAction(edit);
        view.addAction(toggle);
        add.addActionListener(e -> openForm(null));
        edit.addActionListener(e -> {
            ServiceRow r = selected();
            if (r != null) {
                openForm(r);
            }
        });
        toggle.addActionListener(e -> toggle());
        view.setSearchHandler(this::reload);
        view.setOnShowListener(this::reload);
    }

    private ServiceRow selected() {
        int i = view.getSelectedIndex();
        if (i < 0 || i >= rows.size()) {
            view.showError("Vui lòng chọn một dịch vụ trong bảng.");
            return null;
        }
        return rows.get(i);
    }

    private void reload() {
        final String kw = view.getKeyword();
        Async.run(() -> service.searchServices(kw), result -> {
            rows = result;
            List<Object[]> data = new ArrayList<>();
            for (ServiceRow r : rows) {
                data.add(new Object[]{r.service.getServiceId(), r.service.getName(),
                        r.service.getDescription() == null ? "" : r.service.getDescription(),
                        Format.money(r.service.getPrice()), r.timesUsed,
                        r.service.isActive() ? "Hoạt động" : "Ngừng hoạt động"});
            }
            view.setRows(data);
        }, view::showError);
    }

    private void openForm(ServiceRow row) {
        Window owner = SwingUtilities.getWindowAncestor(view);
        final int id = row == null ? 0 : row.service.getServiceId();
        FormDialog dlg = new FormDialog(owner, row == null ? "Thêm dịch vụ" : "Sửa dịch vụ", "Lưu");
        JTextField name = AdminUi.field(row == null ? "" : row.service.getName(), 26);
        JTextField desc = AdminUi.field(row == null || row.service.getDescription() == null ? "" : row.service.getDescription(), 26);
        JTextField price = AdminUi.field(row == null ? "" : row.service.getPrice().toPlainString(), 26);
        dlg.form().addRow("Tên dịch vụ *", name);
        dlg.form().addRow("Mô tả", desc);
        dlg.form().addRow("Giá (đồng) *", price);
        if (row != null && row.timesUsed > 0) {
            dlg.form().addFull(Theme.mutedLabel("Đổi giá chỉ áp dụng cho lịch đặt sau này; lịch cũ giữ giá đã lưu."));
        }
        dlg.getSaveButton().addActionListener(e -> {
            dlg.setError("");
            final BigDecimal p;
            try {
                p = AdminUi.parseMoney(price.getText(), "Giá dịch vụ");
            } catch (ValidationException ex) {
                dlg.setError(ex.getMessage());
                return;
            }
            dlg.setBusy(true);
            final String n = name.getText();
            final String d = desc.getText();
            Async.run(() -> {
                service.saveService(id, n, d, p);
                return Boolean.TRUE;
            }, ok -> {
                dlg.dispose();
                view.showInfo(id == 0 ? "Đã thêm dịch vụ." : "Đã cập nhật dịch vụ.");
                reload();
            }, msg -> {
                dlg.setBusy(false);
                dlg.setError(msg);
            });
        });
        dlg.open();
    }

    private void toggle() {
        ServiceRow r = selected();
        if (r == null) {
            return;
        }
        String msg = r.service.isActive()
                ? "Vô hiệu hóa dịch vụ \"" + r.service.getName() + "\"?\nDịch vụ sẽ không còn hiển thị khi đặt lịch; "
                        + "lịch hẹn cũ giữ nguyên."
                : "Kích hoạt lại dịch vụ \"" + r.service.getName() + "\"?";
        if (JOptionPane.showConfirmDialog(view, msg, "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        final int id = r.service.getServiceId();
        Async.run(() -> service.toggleService(id), now -> {
            view.showInfo(now ? "Đã kích hoạt dịch vụ." : "Đã vô hiệu hóa dịch vụ.");
            reload();
        }, view::showError);
    }
}

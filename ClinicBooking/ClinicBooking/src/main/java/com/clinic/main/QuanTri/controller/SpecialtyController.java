package com.clinic.main.QuanTri.controller;

import com.clinic.DungChung.util.Async;
import com.clinic.DungChung.view.component.FormDialog;
import com.clinic.DungChung.view.component.ListScreenPanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.QuanTri.model.SpecialtyRow;
import com.clinic.main.QuanTri.service.CatalogAdminService;

import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;

/** Quản lý chuyên khoa: tìm kiếm, thêm, sửa, vô hiệu hóa/kích hoạt. */
public class SpecialtyController {
    private final ListScreenPanel view;
    private final CatalogAdminService service;
    private List<SpecialtyRow> rows = new ArrayList<>();

    public SpecialtyController(ListScreenPanel view, CatalogAdminService service) {
        this.view = view;
        this.service = service;
        RoundedButton add = Theme.primaryButton("Thêm chuyên khoa");
        RoundedButton edit = Theme.secondaryButton("Sửa");
        RoundedButton toggle = Theme.dangerButton("Vô hiệu hóa / Kích hoạt");
        view.addAction(add);
        view.addAction(edit);
        view.addAction(toggle);
        add.addActionListener(e -> openForm(null));
        edit.addActionListener(e -> {
            SpecialtyRow r = selected();
            if (r != null) {
                openForm(r);
            }
        });
        toggle.addActionListener(e -> toggle());
        view.setSearchHandler(this::reload);
        view.setOnShowListener(this::reload);
    }

    private SpecialtyRow selected() {
        int i = view.getSelectedIndex();
        if (i < 0 || i >= rows.size()) {
            view.showError("Vui lòng chọn một chuyên khoa trong bảng.");
            return null;
        }
        return rows.get(i);
    }

    private void reload() {
        final String kw = view.getKeyword();
        Async.run(() -> service.searchSpecialties(kw), result -> {
            rows = result;
            List<Object[]> data = new ArrayList<>();
            for (SpecialtyRow r : rows) {
                data.add(new Object[]{r.specialty.getSpecialtyId(), r.specialty.getName(),
                        r.specialty.getDescription() == null ? "" : r.specialty.getDescription(), r.activeDoctors,
                        r.specialty.isActive() ? "Hoạt động" : "Ngừng hoạt động"});
            }
            view.setRows(data);
        }, view::showError);
    }

    private void openForm(SpecialtyRow row) {
        Window owner = SwingUtilities.getWindowAncestor(view);
        final int id = row == null ? 0 : row.specialty.getSpecialtyId();
        FormDialog dlg = new FormDialog(owner, row == null ? "Thêm chuyên khoa" : "Sửa chuyên khoa", "Lưu");
        JTextField name = AdminUi.field(row == null ? "" : row.specialty.getName(), 26);
        JTextArea desc = new JTextArea(row == null || row.specialty.getDescription() == null ? "" : row.specialty.getDescription());
        dlg.form().addRow("Tên chuyên khoa *", name);
        dlg.form().addRow("Mô tả", AdminUi.area(desc, 4));
        dlg.getSaveButton().addActionListener(e -> {
            dlg.setError("");
            dlg.setBusy(true);
            final String n = name.getText();
            final String d = desc.getText();
            Async.run(() -> {
                service.saveSpecialty(id, n, d);
                return Boolean.TRUE;
            }, ok -> {
                dlg.dispose();
                view.showInfo(id == 0 ? "Đã thêm chuyên khoa." : "Đã cập nhật chuyên khoa.");
                reload();
            }, msg -> {
                dlg.setBusy(false);
                dlg.setError(msg);
            });
        });
        dlg.open();
    }

    private void toggle() {
        SpecialtyRow r = selected();
        if (r == null) {
            return;
        }
        boolean disabling = r.specialty.isActive();
        String msg = disabling
                ? "Vô hiệu hóa chuyên khoa \"" + r.specialty.getName() + "\"?\nHiện có " + r.activeDoctors
                        + " bác sĩ đang hoạt động thuộc chuyên khoa này; họ sẽ không hiển thị khi bệnh nhân đặt lịch "
                        + "cho đến khi kích hoạt lại. Dữ liệu lịch sử được giữ nguyên."
                : "Kích hoạt lại chuyên khoa \"" + r.specialty.getName() + "\"?";
        if (JOptionPane.showConfirmDialog(view, msg, "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        final int id = r.specialty.getSpecialtyId();
        Async.run(() -> service.toggleSpecialty(id), now -> {
            view.showInfo(now ? "Đã kích hoạt chuyên khoa." : "Đã vô hiệu hóa chuyên khoa.");
            reload();
        }, view::showError);
    }
}

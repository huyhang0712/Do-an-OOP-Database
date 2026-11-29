package com.clinic.main.QuanTri.controller;

import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.model.Medicine;
import com.clinic.DungChung.util.Async;
import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.FormDialog;
import com.clinic.DungChung.view.component.ListScreenPanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.QuanTri.model.MedicineRow;
import com.clinic.main.QuanTri.service.CatalogAdminService;

import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Window;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Quản lý danh mục thuốc: tìm kiếm, thêm, sửa, vô hiệu hóa/kích hoạt. */
public class MedicineController {
    private final ListScreenPanel view;
    private final CatalogAdminService service;
    private List<MedicineRow> rows = new ArrayList<>();

    public MedicineController(ListScreenPanel view, CatalogAdminService service) {
        this.view = view;
        this.service = service;
        RoundedButton add = Theme.primaryButton("Thêm thuốc");
        RoundedButton edit = Theme.secondaryButton("Sửa");
        RoundedButton toggle = Theme.dangerButton("Vô hiệu hóa / Kích hoạt");
        view.addAction(add);
        view.addAction(edit);
        view.addAction(toggle);
        add.addActionListener(e -> openForm(null));
        edit.addActionListener(e -> {
            MedicineRow r = selected();
            if (r != null) {
                openForm(r);
            }
        });
        toggle.addActionListener(e -> toggle());
        view.setSearchHandler(this::reload);
        view.setOnShowListener(this::reload);
    }

    private MedicineRow selected() {
        int i = view.getSelectedIndex();
        if (i < 0 || i >= rows.size()) {
            view.showError("Vui lòng chọn một loại thuốc trong bảng.");
            return null;
        }
        return rows.get(i);
    }

    private void reload() {
        final String kw = view.getKeyword();
        Async.run(() -> service.searchMedicines(kw), result -> {
            rows = result;
            List<Object[]> data = new ArrayList<>();
            for (MedicineRow r : rows) {
                Medicine m = r.medicine;
                data.add(new Object[]{m.getMedicineId(), m.getName(), Format.nz(m.getActiveIng()), Format.nz(m.getUnit()),
                        Format.money(m.getPrice()), Format.nz(m.getInstruction()), r.timesPrescribed,
                        m.isActive() ? "Hoạt động" : "Ngừng hoạt động"});
            }
            view.setRows(data);
        }, view::showError);
    }

    private void openForm(MedicineRow row) {
        Window owner = SwingUtilities.getWindowAncestor(view);
        final Medicine m = row == null ? null : row.medicine;
        final int id = m == null ? 0 : m.getMedicineId();
        FormDialog dlg = new FormDialog(owner, m == null ? "Thêm thuốc" : "Sửa thuốc", "Lưu");
        JTextField name = AdminUi.field(m == null ? "" : m.getName(), 26);
        JTextField ing = AdminUi.field(m == null ? "" : Format.nz(m.getActiveIng()), 26);
        JTextField unit = AdminUi.field(m == null ? "" : Format.nz(m.getUnit()), 26);
        JTextField price = AdminUi.field(m == null || m.getPrice() == null ? "" : m.getPrice().toPlainString(), 26);
        JTextField ins = AdminUi.field(m == null ? "" : Format.nz(m.getInstruction()), 26);
        dlg.form().addRow("Tên thuốc *", name);
        dlg.form().addRow("Hoạt chất", ing);
        dlg.form().addRow("Đơn vị tính *", unit);
        dlg.form().addRow("Giá (đồng) *", price);
        dlg.form().addRow("Hướng dẫn sử dụng", ins);
        dlg.getSaveButton().addActionListener(e -> {
            dlg.setError("");
            final BigDecimal p;
            try {
                p = AdminUi.parseMoney(price.getText(), "Giá thuốc");
            } catch (ValidationException ex) {
                dlg.setError(ex.getMessage());
                return;
            }
            dlg.setBusy(true);
            final String n = name.getText(), a = ing.getText(), u = unit.getText(), i = ins.getText();
            Async.run(() -> {
                service.saveMedicine(id, n, a, u, p, i);
                return Boolean.TRUE;
            }, ok -> {
                dlg.dispose();
                view.showInfo(id == 0 ? "Đã thêm thuốc." : "Đã cập nhật thuốc.");
                reload();
            }, msg -> {
                dlg.setBusy(false);
                dlg.setError(msg);
            });
        });
        dlg.open();
    }

    private void toggle() {
        MedicineRow r = selected();
        if (r == null) {
            return;
        }
        String msg = r.medicine.isActive()
                ? "Vô hiệu hóa thuốc \"" + r.medicine.getName() + "\"?\nBác sĩ sẽ không kê được thuốc này nữa; "
                        + "đơn thuốc cũ giữ nguyên."
                : "Kích hoạt lại thuốc \"" + r.medicine.getName() + "\"?";
        if (JOptionPane.showConfirmDialog(view, msg, "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        final int id = r.medicine.getMedicineId();
        Async.run(() -> service.toggleMedicine(id), now -> {
            view.showInfo(now ? "Đã kích hoạt thuốc." : "Đã vô hiệu hóa thuốc.");
            reload();
        }, view::showError);
    }
}

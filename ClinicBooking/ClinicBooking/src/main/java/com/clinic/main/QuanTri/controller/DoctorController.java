package com.clinic.main.QuanTri.controller;

import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.model.Specialty;
import com.clinic.DungChung.util.Async;
import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.Choice;
import com.clinic.DungChung.view.component.FormDialog;
import com.clinic.DungChung.view.component.ListScreenPanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.QuanTri.model.DoctorInput;
import com.clinic.main.QuanTri.model.DoctorRow;
import com.clinic.main.QuanTri.model.SpecialtyRow;
import com.clinic.main.QuanTri.service.CatalogAdminService;
import com.clinic.main.QuanTri.service.DoctorAdminService;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

/**
 * Quản lý bác sĩ: tạo tài khoản + hồ sơ bác sĩ cùng lúc, sửa thông tin chuyên môn, phân công chuyên khoa,
 * bật/tắt hoạt động chuyên môn.
 */
public class DoctorController {
    private final ListScreenPanel view;
    private final DoctorAdminService service;
    private final CatalogAdminService catalog;
    private final JComboBox<Choice<Integer>> filterSpecialty = new JComboBox<>();
    private List<DoctorRow> rows = new ArrayList<>();
    private boolean loadingFilter;

    public DoctorController(ListScreenPanel view, DoctorAdminService service, CatalogAdminService catalog) {
        this.view = view;
        this.service = service;
        this.catalog = catalog;
        filterSpecialty.setFont(Theme.FONT_BASE);
        view.addFilter(Theme.fieldLabel("Chuyên khoa"));
        view.addFilter(filterSpecialty);
        filterSpecialty.addActionListener(e -> {
            if (!loadingFilter) {
                reload();
            }
        });
        RoundedButton add = Theme.primaryButton("Thêm bác sĩ");
        RoundedButton edit = Theme.secondaryButton("Sửa thông tin / chuyên khoa");
        RoundedButton toggle = Theme.dangerButton("Bật / tắt hoạt động");
        view.addAction(add);
        view.addAction(edit);
        view.addAction(toggle);
        add.addActionListener(e -> openForm(null));
        edit.addActionListener(e -> {
            DoctorRow r = selected();
            if (r != null) {
                openForm(r);
            }
        });
        toggle.addActionListener(e -> toggle());
        view.setSearchHandler(this::reload);
        view.setOnShowListener(this::onShow);
    }

    private void onShow() {
        Async.run(() -> catalog.searchSpecialties(""), list -> {
            loadingFilter = true;
            filterSpecialty.removeAllItems();
            filterSpecialty.addItem(new Choice<>("Tất cả", null));
            for (SpecialtyRow r : list) {
                filterSpecialty.addItem(new Choice<>(r.specialty.getName(), r.specialty.getSpecialtyId()));
            }
            loadingFilter = false;
            reload();
        }, view::showError);
    }

    private DoctorRow selected() {
        int i = view.getSelectedIndex();
        if (i < 0 || i >= rows.size()) {
            view.showError("Vui lòng chọn một bác sĩ trong bảng.");
            return null;
        }
        return rows.get(i);
    }

    private void reload() {
        final String kw = view.getKeyword();
        @SuppressWarnings("unchecked")
        Choice<Integer> c = (Choice<Integer>) filterSpecialty.getSelectedItem();
        final Integer spec = c == null ? null : c.getValue();
        Async.run(() -> service.search(kw, spec), result -> {
            rows = result;
            List<Object[]> data = new ArrayList<>();
            for (DoctorRow r : rows) {
                data.add(new Object[]{r.doctorId, r.fullName, r.specialtyName, Format.nz(r.email), Format.nz(r.phone),
                        Format.money(r.consultationFee), r.experience == null ? "" : r.experience + " năm",
                        r.doctorActive ? "Hoạt động" : "Ngừng hoạt động",
                        r.accountActive == null ? "Chưa có tài khoản" : (r.accountActive ? "Bình thường" : "Bị khóa")});
            }
            view.setRows(data);
        }, view::showError);
    }

    private void openForm(DoctorRow row) {
        Window owner = SwingUtilities.getWindowAncestor(view);
        final boolean creating = row == null;
        Async.run(() -> catalog.searchSpecialties(""), specialties -> buildForm(owner, row, creating, specialties),
                view::showError);
    }

    private void buildForm(Window owner, DoctorRow row, boolean creating, List<SpecialtyRow> specialties) {
        FormDialog dlg = new FormDialog(owner, creating ? "Thêm bác sĩ" : "Sửa thông tin bác sĩ", "Lưu");
        JTextField name = AdminUi.field(creating ? "" : row.fullName, 28);
        JTextField email = AdminUi.field(creating ? "" : Format.nz(row.email), 28);
        JTextField phone = AdminUi.field(creating ? "" : Format.nz(row.phone), 28);
        JPasswordField pw = Theme.passwordField(28);
        JComboBox<Choice<Integer>> spec = new JComboBox<>();
        spec.setFont(Theme.FONT_BASE);
        for (SpecialtyRow s : specialties) {
            Specialty sp = s.specialty;
            if (sp.isActive() || (!creating && sp.getSpecialtyId() == row.specialtyId)) {
                spec.addItem(new Choice<>(sp.getName() + (sp.isActive() ? "" : " (ngừng hoạt động)"), sp.getSpecialtyId()));
            }
        }
        if (!creating) {
            AdminUi.select(spec, row.specialtyId);
        }
        JComboBox<String> gender = new JComboBox<>(new String[]{"", "Nam", "Nữ", "Khác"});
        gender.setFont(Theme.FONT_BASE);
        if (!creating && row.gender != null) {
            gender.setSelectedItem(row.gender);
        }
        JTextField dob = AdminUi.field(!creating && row.dob != null ? row.dob.format(AdminUi.DATE) : "", 28);
        JTextField qualification = AdminUi.field(creating ? "" : Format.nz(row.qualification), 28);
        JTextField experience = AdminUi.field(!creating && row.experience != null ? String.valueOf(row.experience) : "", 28);
        JTextField fee = AdminUi.field(!creating && row.consultationFee != null ? row.consultationFee.toPlainString() : "", 28);
        JTextField address = AdminUi.field(creating ? "" : Format.nz(row.address), 28);
        JTextArea bio = new JTextArea(creating ? "" : Format.nz(row.bio));

        dlg.form().addRow("Họ tên *", name);
        dlg.form().addRow("Email", email);
        dlg.form().addRow("Số điện thoại", phone);
        if (creating) {
            dlg.form().addRow("Mật khẩu", pw);
            dlg.form().addFull(Theme.mutedLabel("Để trống mật khẩu: hệ thống tự sinh mật khẩu ngẫu nhiên và hiển thị một lần."));
        }
        dlg.form().addRow("Chuyên khoa *", spec);
        dlg.form().addRow("Phí khám (đồng) *", fee);
        dlg.form().addRow("Trình độ chuyên môn", qualification);
        dlg.form().addRow("Kinh nghiệm (năm)", experience);
        dlg.form().addRow("Giới tính", gender);
        dlg.form().addRow("Ngày sinh (dd/MM/yyyy)", dob);
        dlg.form().addRow("Địa chỉ", address);
        dlg.form().addRow("Giới thiệu", AdminUi.area(bio, 3));

        dlg.getSaveButton().addActionListener(e -> {
            dlg.setError("");
            final DoctorInput in = new DoctorInput();
            try {
                in.fullName = name.getText();
                in.email = email.getText();
                in.phone = phone.getText();
                in.password = new String(pw.getPassword());
                @SuppressWarnings("unchecked")
                Choice<Integer> sel = (Choice<Integer>) spec.getSelectedItem();
                in.specialtyId = sel == null ? null : sel.getValue();
                in.consultationFee = AdminUi.parseMoney(fee.getText(), "Phí khám");
                in.qualification = qualification.getText();
                in.experience = AdminUi.parseOptionalInt(experience.getText(), "Số năm kinh nghiệm");
                in.gender = (String) gender.getSelectedItem();
                in.dob = AdminUi.parseOptionalDate(dob.getText(), "Ngày sinh");
                in.address = address.getText();
                in.bio = bio.getText();
            } catch (ValidationException ex) {
                dlg.setError(ex.getMessage());
                return;
            }
            dlg.setBusy(true);
            if (creating) {
                Async.run(() -> service.createDoctor(in), cred -> {
                    dlg.dispose();
                    AdminUi.showCredentials(view, "Đã tạo tài khoản bác sĩ", cred);
                    reload();
                }, msg -> {
                    dlg.setBusy(false);
                    dlg.setError(msg);
                });
            } else {
                Async.run(() -> {
                    service.updateDoctor(row.doctorId, in);
                    return Boolean.TRUE;
                }, ok -> {
                    dlg.dispose();
                    view.showInfo("Đã cập nhật thông tin bác sĩ.");
                    reload();
                }, msg -> {
                    dlg.setBusy(false);
                    dlg.setError(msg);
                });
            }
        });
        dlg.open();
    }

    private void toggle() {
        DoctorRow r = selected();
        if (r == null) {
            return;
        }
        final int id = r.doctorId;
        final boolean disabling = r.doctorActive;
        Async.run(() -> disabling ? service.countOpenAppointments(id) : 0, open -> {
            String msg = disabling
                    ? "Ngừng hoạt động bác sĩ \"" + r.fullName + "\"?\nBác sĩ sẽ không hiển thị khi bệnh nhân đặt lịch."
                            + (open > 0 ? "\nLưu ý: bác sĩ còn " + open + " lịch hẹn chưa kết thúc (vẫn giữ nguyên)." : "")
                    : "Cho bác sĩ \"" + r.fullName + "\" hoạt động trở lại?";
            if (JOptionPane.showConfirmDialog(view, msg, "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            Async.run(() -> service.toggleActive(id), now -> {
                view.showInfo(now ? "Bác sĩ đã hoạt động trở lại." : "Đã ngừng hoạt động bác sĩ.");
                reload();
            }, view::showError);
        }, view::showError);
    }
}

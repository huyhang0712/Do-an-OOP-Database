package com.clinic.main.QuanTri.controller;

import com.clinic.DungChung.model.Role;
import com.clinic.DungChung.model.User;
import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.util.Async;
import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.Choice;
import com.clinic.DungChung.view.component.FormDialog;
import com.clinic.DungChung.view.component.ListScreenPanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.QuanTri.model.SpecialtyRow;
import com.clinic.main.QuanTri.service.CatalogAdminService;
import com.clinic.main.QuanTri.service.UserService;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Window;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Quản lý tài khoản: tìm/lọc, thêm quản trị viên, sửa, khóa/mở khóa, đặt lại mật khẩu, phân quyền. */
public class AccountController {
    private final ListScreenPanel view;
    private final UserService service;
    private final CatalogAdminService catalog;
    private final JComboBox<Choice<Role>> filterRole = new JComboBox<>();
    private List<User> users = new ArrayList<>();

    public AccountController(ListScreenPanel view, UserService service, CatalogAdminService catalog) {
        this.view = view;
        this.service = service;
        this.catalog = catalog;
        filterRole.setFont(Theme.FONT_BASE);
        filterRole.addItem(new Choice<>("Tất cả vai trò", null));
        for (Role r : Role.values()) {
            filterRole.addItem(new Choice<>(r.getDisplayName(), r));
        }
        view.addFilter(filterRole);
        filterRole.addActionListener(e -> reload());

        RoundedButton add = Theme.primaryButton("Thêm quản trị viên");
        RoundedButton edit = Theme.secondaryButton("Sửa thông tin");
        RoundedButton lock = Theme.dangerButton("Khóa / Mở khóa");
        RoundedButton reset = Theme.secondaryButton("Đặt lại mật khẩu");
        RoundedButton role = Theme.secondaryButton("Phân quyền");
        view.addAction(add);
        view.addAction(edit);
        view.addAction(lock);
        view.addAction(reset);
        view.addAction(role);
        add.addActionListener(e -> openAddAdmin());
        edit.addActionListener(e -> {
            User u = selected();
            if (u != null) {
                openEdit(u);
            }
        });
        lock.addActionListener(e -> toggleLock());
        reset.addActionListener(e -> resetPassword());
        role.addActionListener(e -> changeRole());
        view.setSearchHandler(this::reload);
        view.setOnShowListener(this::reload);
    }

    private User selected() {
        int i = view.getSelectedIndex();
        if (i < 0 || i >= users.size()) {
            view.showError("Vui lòng chọn một tài khoản trong bảng.");
            return null;
        }
        return users.get(i);
    }

    private int actorId() {
        return SessionManager.getInstance().getCurrentUser().getUserId();
    }

    private void reload() {
        final String kw = view.getKeyword();
        @SuppressWarnings("unchecked")
        Choice<Role> c = (Choice<Role>) filterRole.getSelectedItem();
        final Role role = c == null ? null : c.getValue();
        Async.run(() -> service.search(kw, role), result -> {
            users = result;
            List<Object[]> data = new ArrayList<>();
            for (User u : users) {
                data.add(new Object[]{u.getUserId(), u.getFullName(), Format.nz(u.getEmail()), Format.nz(u.getPhone()),
                        u.getRole() == null ? "(vai trò không hợp lệ)" : u.getRole().getDisplayName(),
                        u.isActive() ? "Hoạt động" : "Bị khóa"});
            }
            view.setRows(data);
        }, view::showError);
    }

    private void openAddAdmin() {
        Window owner = SwingUtilities.getWindowAncestor(view);
        FormDialog dlg = new FormDialog(owner, "Thêm quản trị viên", "Tạo tài khoản");
        JTextField name = AdminUi.field("", 26);
        JTextField email = AdminUi.field("", 26);
        JTextField phone = AdminUi.field("", 26);
        JPasswordField pw = Theme.passwordField(26);
        dlg.form().addRow("Họ tên *", name);
        dlg.form().addRow("Email", email);
        dlg.form().addRow("Số điện thoại", phone);
        dlg.form().addRow("Mật khẩu", pw);
        dlg.form().addFull(Theme.mutedLabel("Cần email hoặc SĐT. Để trống mật khẩu để hệ thống tự sinh. "
                + "Tài khoản bác sĩ được tạo ở màn hình \"Quản lý bác sĩ\"."));
        dlg.getSaveButton().addActionListener(e -> {
            dlg.setError("");
            dlg.setBusy(true);
            final String n = name.getText(), m = email.getText(), p = phone.getText(), w = new String(pw.getPassword());
            Async.run(() -> service.createAdmin(n, m, p, w), cred -> {
                dlg.dispose();
                AdminUi.showCredentials(view, "Đã tạo tài khoản quản trị", cred);
                reload();
            }, msg -> {
                dlg.setBusy(false);
                dlg.setError(msg);
            });
        });
        dlg.open();
    }

    private void openEdit(User u) {
        if (u.getRole() == Role.ADMIN) {
            view.showError("Thông tin tài khoản quản trị chỉ được sửa ở mục \"Thông tin cá nhân\" của chính tài khoản đó.");
            return;
        }
        Window owner = SwingUtilities.getWindowAncestor(view);
        FormDialog dlg = new FormDialog(owner, "Sửa tài khoản", "Lưu");
        JTextField name = AdminUi.field(u.getFullName(), 26);
        JTextField email = AdminUi.field(Format.nz(u.getEmail()), 26);
        JTextField phone = AdminUi.field(Format.nz(u.getPhone()), 26);
        dlg.form().addRow("Họ tên *", name);
        dlg.form().addRow("Email", email);
        dlg.form().addRow("Số điện thoại", phone);
        dlg.getSaveButton().addActionListener(e -> {
            dlg.setError("");
            dlg.setBusy(true);
            final String n = name.getText(), m = email.getText(), p = phone.getText();
            Async.run(() -> {
                service.updateAccount(u.getUserId(), n, m, p);
                return Boolean.TRUE;
            }, ok -> {
                dlg.dispose();
                view.showInfo("Đã cập nhật tài khoản.");
                reload();
            }, msg -> {
                dlg.setBusy(false);
                dlg.setError(msg);
            });
        });
        dlg.open();
    }

    private void toggleLock() {
        User u = selected();
        if (u == null) {
            return;
        }
        String msg = u.isActive()
                ? "Khóa tài khoản \"" + u.getFullName() + "\"?\nNgười dùng sẽ không đăng nhập được; dữ liệu lịch sử được giữ nguyên."
                : "Mở khóa tài khoản \"" + u.getFullName() + "\"?";
        if (JOptionPane.showConfirmDialog(view, msg, "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        final int id = u.getUserId();
        Async.run(() -> service.toggleActive(actorId(), id), now -> {
            view.showInfo(now ? "Đã mở khóa tài khoản." : "Đã khóa tài khoản.");
            reload();
        }, view::showError);
    }

    private void resetPassword() {
        User u = selected();
        if (u == null) {
            return;
        }
        if (JOptionPane.showConfirmDialog(view, "Đặt lại mật khẩu cho \"" + u.getFullName()
                + "\"?\nMật khẩu mới được sinh ngẫu nhiên và chỉ hiển thị một lần.", "Xác nhận",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        final int id = u.getUserId();
        Async.run(() -> service.resetPassword(actorId(), id),
                cred -> AdminUi.showCredentials(view, "Đã đặt lại mật khẩu", cred), view::showError);
    }

    private void changeRole() {
        User u = selected();
        if (u == null) {
            return;
        }
        Window owner = SwingUtilities.getWindowAncestor(view);
        Async.run(() -> catalog.searchSpecialties(""), specialties -> {
            FormDialog dlg = new FormDialog(owner, "Phân quyền tài khoản", "Đổi vai trò");
            JComboBox<Choice<Role>> role = new JComboBox<>();
            role.setFont(Theme.FONT_BASE);
            for (Role r : Role.values()) {
                role.addItem(new Choice<>(r.getDisplayName(), r));
            }
            JComboBox<Choice<Integer>> spec = new JComboBox<>();
            spec.setFont(Theme.FONT_BASE);
            for (SpecialtyRow s : specialties) {
                if (s.specialty.isActive()) {
                    spec.addItem(new Choice<>(s.specialty.getName(), s.specialty.getSpecialtyId()));
                }
            }
            JTextField fee = AdminUi.field("", 20);
            dlg.form().addRow("Tài khoản", Theme.mutedLabel(u.getFullName() + " - hiện là "
                    + (u.getRole() == null ? "(không hợp lệ)" : u.getRole().getDisplayName())));
            dlg.form().addRow("Vai trò mới", role);
            dlg.form().addRow("Chuyên khoa (nếu là Bác sĩ)", spec);
            dlg.form().addRow("Phí khám (nếu là Bác sĩ)", fee);
            dlg.getSaveButton().addActionListener(e -> {
                dlg.setError("");
                @SuppressWarnings("unchecked")
                Choice<Role> rc = (Choice<Role>) role.getSelectedItem();
                final Role newRole = rc.getValue();
                @SuppressWarnings("unchecked")
                Choice<Integer> sc = (Choice<Integer>) spec.getSelectedItem();
                final Integer specId = sc == null ? null : sc.getValue();
                BigDecimal feeValue = null;
                if (newRole == Role.DOCTOR) {
                    try {
                        feeValue = AdminUi.parseMoney(fee.getText(), "Phí khám");
                    } catch (Exception ex) {
                        dlg.setError(ex.getMessage());
                        return;
                    }
                }
                final BigDecimal f = feeValue;
                if (JOptionPane.showConfirmDialog(dlg, "Đổi vai trò của \"" + u.getFullName() + "\" thành "
                        + newRole.getDisplayName() + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                    return;
                }
                dlg.setBusy(true);
                Async.run(() -> {
                    service.changeRole(actorId(), u.getUserId(), newRole, specId, f);
                    return Boolean.TRUE;
                }, ok -> {
                    dlg.dispose();
                    view.showInfo("Đã đổi vai trò.");
                    reload();
                }, msg -> {
                    dlg.setBusy(false);
                    dlg.setError(msg);
                });
            });
            dlg.open();
        }, view::showError);
    }
}

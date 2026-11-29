package com.clinic.main.QuanTri.view;

import com.clinic.DungChung.view.component.FormPanel;
import com.clinic.DungChung.view.component.ReloadablePanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;

/** Thông tin cá nhân và đổi mật khẩu của quản trị viên. */
public class AdminProfilePanel extends ReloadablePanel {
    private static final long serialVersionUID = 1L;

    private final JTextField tfName = Theme.textField(28);
    private final JTextField tfEmail = Theme.textField(28);
    private final JTextField tfPhone = Theme.textField(28);
    private final JPasswordField pfOld = Theme.passwordField(28);
    private final JPasswordField pfNew = Theme.passwordField(28);
    private final JPasswordField pfConfirm = Theme.passwordField(28);
    private final RoundedButton btnSave = Theme.primaryButton("Lưu thông tin");
    private final RoundedButton btnChange = Theme.primaryButton("Đổi mật khẩu");

    public AdminProfilePanel() {
        super("Thông tin cá nhân");
        FormPanel form = new FormPanel();
        form.addFull(Theme.heading("Thông tin tài khoản"));
        form.addRow("Họ tên *", tfName);
        form.addRow("Email", tfEmail);
        form.addRow("Số điện thoại", tfPhone);
        form.addFull(btnSave);
        form.addFull(Theme.heading("Đổi mật khẩu"));
        form.addRow("Mật khẩu hiện tại", pfOld);
        form.addRow("Mật khẩu mới", pfNew);
        form.addRow("Nhập lại mật khẩu mới", pfConfirm);
        form.addFull(btnChange);
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)));
        card.add(form, BorderLayout.NORTH);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(card, BorderLayout.WEST);
        getBody().add(holder, BorderLayout.NORTH);
    }

    public void setProfile(String name, String email, String phone) {
        tfName.setText(name == null ? "" : name);
        tfEmail.setText(email == null ? "" : email);
        tfPhone.setText(phone == null ? "" : phone);
    }

    public String getName_() { return tfName.getText(); }
    public String getEmail() { return tfEmail.getText(); }
    public String getPhone() { return tfPhone.getText(); }
    public String getOld() { return new String(pfOld.getPassword()); }
    public String getNew() { return new String(pfNew.getPassword()); }
    public String getConfirmPassword() { return new String(pfConfirm.getPassword()); }

    public void clearPasswords() {
        pfOld.setText("");
        pfNew.setText("");
        pfConfirm.setText("");
    }

    public RoundedButton getSaveButton() { return btnSave; }
    public RoundedButton getChangeButton() { return btnChange; }
}

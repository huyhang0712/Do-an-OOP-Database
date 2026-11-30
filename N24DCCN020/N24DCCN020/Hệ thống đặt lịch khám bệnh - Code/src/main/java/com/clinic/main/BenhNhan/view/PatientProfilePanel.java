package com.clinic.main.BenhNhan.view;

import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.DateField;
import com.clinic.DungChung.view.component.FormPanel;
import com.clinic.DungChung.view.component.ReloadablePanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BenhNhan.service.AccountService;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;

/**
 * Màn hình hồ sơ cá nhân của bệnh nhân: cập nhật thông tin và đổi mật khẩu.
 */
public class PatientProfilePanel extends ReloadablePanel {

    private static final long serialVersionUID = 1L;

    private final JTextField tfName = Theme.textField(24);
    private final DateField dobField = new DateField(LocalDate.of(2000, 1, 1));
    private final JComboBox<String> cbGender = new JComboBox<>(AccountService.GENDERS.toArray(new String[0]));
    private final JTextField tfAddress = Theme.textField(24);
    private final JTextField tfEmail = Theme.textField(24);
    private final JTextField tfPhone = Theme.textField(24);
    private final RoundedButton btnSave = Theme.primaryButton("Lưu thông tin");

    private final JPasswordField pfOld = Theme.passwordField(24);
    private final JPasswordField pfNew = Theme.passwordField(24);
    private final JPasswordField pfConfirm = Theme.passwordField(24);
    private final RoundedButton btnChangePassword = Theme.primaryButton("Đổi mật khẩu");

    public PatientProfilePanel() {
        super("Hồ sơ cá nhân");
        dobField.setPreferredSize(new Dimension(160, 36));

        FormPanel info = new FormPanel();
        info.addRow("Họ và tên", tfName);
        info.addRow("Ngày sinh", dobField);
        info.addRow("Giới tính", cbGender);
        info.addRow("Địa chỉ", tfAddress);
        info.addRow("Email", tfEmail);
        info.addRow("Số điện thoại", tfPhone);
        info.addFull(btnSave);
        info.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        FormPanel pass = new FormPanel();
        pass.addRow("Mật khẩu hiện tại", pfOld);
        pass.addRow("Mật khẩu mới", pfNew);
        pass.addRow("Nhập lại mật khẩu mới", pfConfirm);
        pass.addFull(btnChangePassword);
        pass.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JPanel left = section("Thông tin cá nhân", info);
        JPanel right = section("Đổi mật khẩu", pass);
        JPanel grid = new JPanel(new java.awt.GridLayout(1, 2, 24, 0));
        grid.setOpaque(false);
        grid.add(left);
        grid.add(right);
        getBody().setLayout(new BorderLayout());
        getBody().add(grid, BorderLayout.NORTH);
    }

    private JPanel section(String title, JPanel content) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(Theme.heading(title), BorderLayout.NORTH);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(content, BorderLayout.NORTH);
        p.add(top, BorderLayout.CENTER);
        return p;
    }

    public void fill(String name, LocalDate dob, String gender, String address, String email, String phone) {
        tfName.setText(Format.nz(name));
        if (dob != null) {
            dobField.setDate(dob);
        }
        if (gender != null) {
            cbGender.setSelectedItem(gender);
        }
        tfAddress.setText(Format.nz(address));
        tfEmail.setText(Format.nz(email));
        tfPhone.setText(Format.nz(phone));
    }

    public void clearPasswords() {
        pfOld.setText("");
        pfNew.setText("");
        pfConfirm.setText("");
    }

    public String getName() {
        return tfName.getText();
    }

    public LocalDate getDob() {
        return dobField.getDate();
    }

    public String getGender() {
        return (String) cbGender.getSelectedItem();
    }

    public String getAddress() {
        return tfAddress.getText();
    }

    public String getEmail() {
        return tfEmail.getText();
    }

    public String getPhone() {
        return tfPhone.getText();
    }

    public String getOldPassword() {
        return new String(pfOld.getPassword());
    }

    public String getNewPassword() {
        return new String(pfNew.getPassword());
    }

    public String getConfirmPassword() {
        return new String(pfConfirm.getPassword());
    }

    public RoundedButton getSaveButton() {
        return btnSave;
    }

    public RoundedButton getChangePasswordButton() {
        return btnChangePassword;
    }
}

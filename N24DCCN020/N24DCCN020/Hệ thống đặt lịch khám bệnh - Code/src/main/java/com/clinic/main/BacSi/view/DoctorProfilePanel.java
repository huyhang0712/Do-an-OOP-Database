package com.clinic.main.BacSi.view;

import com.clinic.DungChung.model.Doctor;
import com.clinic.DungChung.model.User;
import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.DateField;
import com.clinic.DungChung.view.component.FormPanel;
import com.clinic.DungChung.view.component.ReloadablePanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BacSi.model.DoctorProfile;
import com.clinic.main.BacSi.service.ProfileService;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;

/**
 * Màn hình thông tin cá nhân của bác sĩ: cập nhật thông tin cá nhân và đổi mật khẩu.
 * Chuyên khoa, trình độ và số năm kinh nghiệm do quản trị viên quản lý nên chỉ hiển thị.
 */
public class DoctorProfilePanel extends ReloadablePanel {

    private static final long serialVersionUID = 1L;

    private final JTextField tfName = Theme.textField(24);
    private final DateField dobField = new DateField(LocalDate.of(1990, 1, 1));
    private final JComboBox<String> cbGender = new JComboBox<>(ProfileService.GENDERS.toArray(new String[0]));
    private final JTextField tfAddress = Theme.textField(24);
    private final JTextField tfEmail = Theme.textField(24);
    private final JTextField tfPhone = Theme.textField(24);
    private final JTextField tfSpecialty = Theme.textField(24);
    private final JTextField tfQualification = Theme.textField(24);
    private final JTextField tfExperience = Theme.textField(24);
    private final RoundedButton btnSave = Theme.primaryButton("Lưu thông tin");

    private final JPasswordField pfOld = Theme.passwordField(24);
    private final JPasswordField pfNew = Theme.passwordField(24);
    private final JPasswordField pfConfirm = Theme.passwordField(24);
    private final RoundedButton btnChangePassword = Theme.primaryButton("Đổi mật khẩu");

    public DoctorProfilePanel() {
        super("Thông tin cá nhân");
        dobField.setPreferredSize(new Dimension(160, 36));
        for (JTextField f : new JTextField[]{tfSpecialty, tfQualification, tfExperience}) {
            f.setEditable(false);
        }

        FormPanel info = new FormPanel();
        info.addRow("Họ và tên", tfName);
        info.addRow("Ngày sinh", dobField);
        info.addRow("Giới tính", cbGender);
        info.addRow("Địa chỉ", tfAddress);
        info.addRow("Email", tfEmail);
        info.addRow("Số điện thoại", tfPhone);
        info.addRow("Chuyên khoa", tfSpecialty);
        info.addRow("Trình độ", tfQualification);
        info.addRow("Số năm kinh nghiệm", tfExperience);
        info.addFull(Theme.mutedLabel("Chuyên khoa, trình độ và kinh nghiệm do quản trị viên cập nhật."));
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

    public void fill(DoctorProfile profile, User user) {
        Doctor d = profile.getDoctor();
        tfName.setText(Format.nz(d.getFullName()));
        if (d.getDob() != null) {
            dobField.setDate(d.getDob());
        }
        if (d.getGender() != null) {
            cbGender.setSelectedItem(d.getGender());
        }
        tfAddress.setText(Format.nz(d.getAddress()));
        tfEmail.setText(Format.nz(user.getEmail()));
        tfPhone.setText(Format.nz(user.getPhone()));
        tfSpecialty.setText(Format.nz(profile.getSpecialtyName()));
        tfQualification.setText(Format.nz(d.getQualification()));
        tfExperience.setText(d.getExperience() == null ? "" : d.getExperience().toString());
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

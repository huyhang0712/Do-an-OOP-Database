package com.clinic.main.BenhNhan.view;

import com.clinic.DungChung.view.component.DateField;
import com.clinic.DungChung.view.component.FormPanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BenhNhan.service.AccountService;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import java.time.LocalDate;

/**
 * Hộp thoại đăng ký tài khoản bệnh nhân bằng SĐT hoặc Email.
 */
public class RegisterDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JTextField tfIdentifier = Theme.textField(22);
    private final JTextField tfName = Theme.textField(22);
    private final DateField dobField = new DateField(LocalDate.of(2000, 1, 1));
    private final JComboBox<String> cbGender = new JComboBox<>(AccountService.GENDERS.toArray(new String[0]));
    private final JPasswordField pfPassword = Theme.passwordField(22);
    private final JPasswordField pfConfirm = Theme.passwordField(22);
    private final JLabel lbError = new JLabel(" ");
    private final RoundedButton btnRegister = Theme.primaryButton("Đăng ký");
    private final RoundedButton btnCancel = Theme.secondaryButton("Hủy");

    public RegisterDialog(Window owner) {
        super(owner, "Đăng ký tài khoản bệnh nhân", ModalityType.APPLICATION_MODAL);
        dobField.setPreferredSize(new Dimension(160, 36));
        FormPanel form = new FormPanel();
        form.addRow("SĐT hoặc Email", tfIdentifier);
        form.addRow("Họ và tên", tfName);
        form.addRow("Ngày sinh", dobField);
        form.addRow("Giới tính", cbGender);
        form.addRow("Mật khẩu", pfPassword);
        form.addRow("Nhập lại mật khẩu", pfConfirm);
        lbError.setForeground(Theme.DANGER);
        form.addFull(lbError);

        JPanel buttons = new JPanel(new java.awt.GridLayout(1, 2, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnCancel);
        buttons.add(btnRegister);

        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        root.add(Theme.title("Đăng ký tài khoản"), BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(btnRegister);
        btnCancel.addActionListener(e -> dispose());
        pack();
        setLocationRelativeTo(owner);
    }

    public String getIdentifier() {
        return tfIdentifier.getText();
    }

    public String getFullName() {
        return tfName.getText();
    }

    public LocalDate getDob() {
        return dobField.getDate();
    }

    public String getGender() {
        return (String) cbGender.getSelectedItem();
    }

    public String getPassword() {
        return new String(pfPassword.getPassword());
    }

    public String getConfirm() {
        return new String(pfConfirm.getPassword());
    }

    public void setError(String message) {
        lbError.setText(message == null || message.isEmpty() ? " " : message);
    }

    public void setBusy(boolean busy) {
        btnRegister.setEnabled(!busy);
        btnRegister.setText(busy ? "Đang xử lý..." : "Đăng ký");
    }

    public RoundedButton getRegisterButton() {
        return btnRegister;
    }
}

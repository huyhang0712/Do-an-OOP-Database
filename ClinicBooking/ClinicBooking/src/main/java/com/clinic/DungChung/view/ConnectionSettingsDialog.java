package com.clinic.DungChung.view;

import com.clinic.DungChung.util.DbSettings;
import com.clinic.DungChung.view.component.FormPanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;

/** Hộp thoại "Cấu hình kết nối SQL Server": nhập thông tin, kiểm tra, tạo database và lưu. */
public class ConnectionSettingsDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    /** Mức độ của dòng trạng thái. */
    public enum Level { INFO, SUCCESS, WARNING, ERROR }

    private static final String WINDOWS_TEXT = "Windows Authentication (tài khoản Windows hiện tại)";
    private static final String SQL_TEXT = "SQL Server Authentication (tên đăng nhập + mật khẩu)";

    private final JTextField tfHost = Theme.textField(22);
    private final JTextField tfPort = Theme.textField(22);
    private final JTextField tfInstance = Theme.textField(22);
    private final JComboBox<String> cbAuth = new JComboBox<>(new String[]{WINDOWS_TEXT, SQL_TEXT});
    private final JTextField tfUser = Theme.textField(22);
    private final JPasswordField pfPassword = Theme.passwordField(22);
    private final JCheckBox chkBigSeed = new JCheckBox("Nạp thêm dữ liệu demo lớn (10 bác sĩ, 20 bệnh nhân, ~300 lịch hẹn)");
    private final JLabel lbStatus = new JLabel(" ");
    private final JProgressBar progress = new JProgressBar();
    private final RoundedButton btnTest = Theme.secondaryButton("Kiểm tra kết nối");
    private final RoundedButton btnInit = Theme.secondaryButton("Tạo database & nạp dữ liệu mẫu");
    private final RoundedButton btnSave = Theme.primaryButton("Lưu & tiếp tục");
    private final RoundedButton btnCancel = Theme.secondaryButton("Đóng");

    public ConnectionSettingsDialog(Window owner, boolean startup) {
        super(owner, "Cấu hình kết nối SQL Server", ModalityType.APPLICATION_MODAL);
        btnCancel.setText(startup ? "Thoát" : "Đóng");
        cbAuth.setFont(Theme.FONT_BASE);
        chkBigSeed.setFont(Theme.FONT_SMALL);
        chkBigSeed.setOpaque(false);
        cbAuth.addActionListener(e -> updateAuthFields());

        FormPanel form = new FormPanel();
        form.addRow("Máy chủ", tfHost);
        form.addRow("Cổng", tfPort);
        form.addRow("Tên instance (nếu có)", tfInstance);
        form.addRow("Kiểu đăng nhập", cbAuth);
        form.addRow("Tên đăng nhập", tfUser);
        form.addRow("Mật khẩu", pfPassword);
        form.addFull(Theme.mutedLabel("Database cố định: " + DbSettings.DATABASE
                + ". Có cổng thì dùng cổng; chỉ khi để trống cổng mới dùng tên instance."));
        form.addFull(chkBigSeed);

        lbStatus.setFont(Theme.FONT_BASE);
        progress.setIndeterminate(true);
        progress.setVisible(false);
        JPanel status = new JPanel(new BorderLayout(0, 4));
        status.setOpaque(false);
        status.add(lbStatus, BorderLayout.CENTER);
        status.add(progress, BorderLayout.SOUTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnCancel);
        buttons.add(btnTest);
        buttons.add(btnInit);
        buttons.add(btnSave);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.title("Kết nối SQL Server"), BorderLayout.NORTH);
        head.add(Theme.mutedLabel("Nhập thông tin máy chủ SQL Server rồi bấm \"Kiểm tra kết nối\"."), BorderLayout.SOUTH);

        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setOpaque(false);
        south.add(status, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        root.add(head, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(btnTest);
        btnInit.setEnabled(false);
        updateAuthFields();
        pack();
        setMinimumSize(new Dimension(720, getHeight()));
        setLocationRelativeTo(owner);
    }

    public void load(DbSettings s) {
        tfHost.setText(s.host);
        tfPort.setText(s.port);
        tfInstance.setText(s.instance);
        cbAuth.setSelectedItem(s.auth == DbSettings.Auth.SQL ? SQL_TEXT : WINDOWS_TEXT);
        tfUser.setText(s.user);
        pfPassword.setText(s.password);
        updateAuthFields();
    }

    public DbSettings readSettings() {
        DbSettings s = new DbSettings();
        s.host = tfHost.getText().trim();
        s.port = tfPort.getText().trim();
        s.instance = tfInstance.getText().trim();
        s.auth = SQL_TEXT.equals(cbAuth.getSelectedItem()) ? DbSettings.Auth.SQL : DbSettings.Auth.WINDOWS;
        s.user = tfUser.getText().trim();
        s.password = new String(pfPassword.getPassword());
        return s;
    }

    private void updateAuthFields() {
        boolean sql = SQL_TEXT.equals(cbAuth.getSelectedItem());
        tfUser.setEnabled(sql);
        pfPassword.setEnabled(sql);
    }

    public void setStatus(String message, Level level) {
        Color c;
        switch (level) {
            case SUCCESS: c = Theme.SUCCESS; break;
            case ERROR: c = Theme.DANGER; break;
            case WARNING: c = new Color(0xB26A00); break;
            default: c = Theme.TEXT; break;
        }
        lbStatus.setForeground(c);
        String text = message == null || message.isEmpty() ? " " : message;
        lbStatus.setText("<html><div style='width:640px'>" + text.replace("&", "&amp;").replace("<", "&lt;")
                .replace("\n", "<br>") + "</div></html>");
        pack();
    }

    public void setBusy(boolean busy) {
        progress.setVisible(busy);
        btnTest.setEnabled(!busy);
        btnSave.setEnabled(!busy);
        if (busy) {
            btnInit.setEnabled(false);
        }
        pack();
    }

    public void setInitEnabled(boolean enabled) {
        btnInit.setEnabled(enabled);
    }

    public boolean isBigSeedSelected() {
        return chkBigSeed.isSelected();
    }

    public RoundedButton getTestButton() { return btnTest; }
    public RoundedButton getInitButton() { return btnInit; }
    public RoundedButton getSaveButton() { return btnSave; }
    public RoundedButton getCancelButton() { return btnCancel; }
}

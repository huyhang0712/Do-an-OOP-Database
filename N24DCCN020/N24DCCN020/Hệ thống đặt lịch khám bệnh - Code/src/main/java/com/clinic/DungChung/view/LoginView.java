package com.clinic.DungChung.view;

import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;

/**
 * Màn hình đăng nhập dùng chung cho cả ba vai trò. Chỉ chứa giao diện, không chứa logic nghiệp vụ.
 */
public class LoginView extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JTextField identifierField = Theme.textField(24);
    private final JPasswordField passwordField = Theme.passwordField(24);
    private final RoundedButton loginButton = Theme.primaryButton("Đăng nhập");
    private final javax.swing.JButton registerLink = linkButton("Đăng ký tài khoản");
    private final javax.swing.JButton forgotLink = linkButton("Quên mật khẩu?");
    private final javax.swing.JButton connectionLink = linkButton("Cấu hình kết nối");
    private final JLabel errorLabel = new JLabel(" ");

    public LoginView() {
        super("Đăng nhập - Hệ thống đặt lịch khám bệnh");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(880, 520);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buildBrandPanel());
        root.add(buildFormPanel());
        setContentPane(root);
        getRootPane().setDefaultButton(loginButton);
    }

    private JPanel buildBrandPanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY_DARK, getWidth(), getHeight(), Theme.PRIMARY));
                g2.fillRect(0, 0, getWidth(), getHeight());
                // biểu tượng chữ thập y tế
                int cx = getWidth() / 2;
                int cy = getHeight() / 2 - 50;
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(cx - 14, cy - 44, 28, 88, 10, 10);
                g2.fillRoundRect(cx - 44, cy - 14, 88, 28, 10, 10);
                g2.dispose();
            }
        };
        JLabel text = new JLabel("<html><div style='text-align:center'><b style='font-size:20px'>PHÒNG KHÁM TƯ NHÂN</b>"
                + "<br><span style='font-size:13px'>Hệ thống đặt lịch khám bệnh</span></div></html>",
                JLabel.CENTER);
        text.setForeground(Color.WHITE);
        text.setBorder(BorderFactory.createEmptyBorder(0, 0, 90, 0));
        panel.add(text, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Theme.BACKGROUND);
        form.setBorder(BorderFactory.createEmptyBorder(60, 50, 40, 50));

        JLabel title = Theme.title("Chào mừng trở lại");
        JLabel subtitle = Theme.mutedLabel("Đăng nhập bằng số điện thoại hoặc email");

        errorLabel.setFont(Theme.FONT_SMALL);
        errorLabel.setForeground(Theme.DANGER);

        loginButton.setPreferredSize(new Dimension(300, 42));
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        addLeft(form, title);
        form.add(Box.createVerticalStrut(4));
        addLeft(form, subtitle);
        form.add(Box.createVerticalStrut(28));
        addLeft(form, Theme.fieldLabel("SĐT hoặc Email"));
        form.add(Box.createVerticalStrut(6));
        addLeft(form, identifierField);
        form.add(Box.createVerticalStrut(16));
        addLeft(form, Theme.fieldLabel("Mật khẩu"));
        form.add(Box.createVerticalStrut(6));
        addLeft(form, passwordField);
        form.add(Box.createVerticalStrut(10));
        addLeft(form, errorLabel);
        form.add(Box.createVerticalStrut(14));
        addLeft(form, loginButton);
        form.add(Box.createVerticalStrut(12));
        JPanel links = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        links.setOpaque(false);
        links.add(registerLink);
        links.add(Box.createHorizontalStrut(16));
        links.add(forgotLink);
        links.add(Box.createHorizontalStrut(16));
        links.add(connectionLink);
        addLeft(form, links);
        return form;
    }

    private static javax.swing.JButton linkButton(String text) {
        javax.swing.JButton b = new javax.swing.JButton(text);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setMargin(new java.awt.Insets(0, 0, 0, 0));
        b.setForeground(Theme.PRIMARY);
        b.setFont(Theme.FONT_BASE);
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return b;
    }

    public void addRegisterListener(ActionListener listener) {
        registerLink.addActionListener(listener);
    }

    public void addConnectionSettingsListener(ActionListener listener) {
        connectionLink.addActionListener(listener);
    }

    public void addForgotPasswordListener(ActionListener listener) {
        forgotLink.addActionListener(listener);
    }

    private static void addLeft(JPanel panel, javax.swing.JComponent component) {
        component.setAlignmentX(LEFT_ALIGNMENT);
        if (component instanceof JTextField) {
            component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
        }
        panel.add(component);
    }

    // ------------------------------------------------------------ API cho Controller

    public String getIdentifier() {
        return identifierField.getText().trim();
    }

    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    public void clearPassword() {
        passwordField.setText("");
    }

    public void setError(String message) {
        errorLabel.setText(message == null || message.isEmpty() ? " " : message);
    }

    /** Khóa nút và hiển thị trạng thái đang xử lý trong lúc xác thực. */
    public void setBusy(boolean busy) {
        loginButton.setEnabled(!busy);
        identifierField.setEnabled(!busy);
        passwordField.setEnabled(!busy);
        loginButton.setText(busy ? "Đang đăng nhập..." : "Đăng nhập");
    }

    public void addLoginListener(ActionListener listener) {
        loginButton.addActionListener(listener);
    }

    public void focusIdentifier() {
        identifierField.requestFocusInWindow();
    }
}

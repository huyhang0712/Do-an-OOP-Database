package com.clinic.DungChung.view.theme;

import com.clinic.DungChung.view.component.RoundedButton;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Bảng màu, font chữ và các hàm dựng component dùng chung để mọi màn hình đồng nhất.
 * Phong cách: tối giản, màu chủ đạo xanh dương và trắng.
 */
public final class Theme {

    // ---- Màu sắc
    public static final Color PRIMARY = new Color(0x1E6FD9);
    public static final Color PRIMARY_DARK = new Color(0x0F4C9E);
    public static final Color PRIMARY_LIGHT = new Color(0xE8F1FD);
    public static final Color SIDEBAR_BG = new Color(0x0C3B85);
    public static final Color SIDEBAR_HOVER = new Color(0x1450A8);
    public static final Color SIDEBAR_SELECTED = new Color(0x1E6FD9);
    public static final Color BACKGROUND = Color.WHITE;
    public static final Color SURFACE = new Color(0xF5F8FC);
    public static final Color BORDER = new Color(0xD5DEEB);
    public static final Color TEXT = new Color(0x1F2A3C);
    public static final Color TEXT_MUTED = new Color(0x6B7A90);
    public static final Color DANGER = new Color(0xD64545);
    public static final Color SUCCESS = new Color(0x2E9E5B);

    // ---- Font chữ
    private static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_BASE = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font(FONT_FAMILY, Font.BOLD, 17);

    private Theme() {
    }

    /** Áp dụng font/màu mặc định cho toàn ứng dụng. Gọi một lần trước khi tạo cửa sổ. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // dùng giao diện mặc định
        }
        String[] fontKeys = {"Label.font", "Button.font", "TextField.font", "PasswordField.font", "TextArea.font",
                "ComboBox.font", "Table.font", "TableHeader.font", "OptionPane.messageFont",
                "OptionPane.buttonFont", "ToolTip.font", "CheckBox.font", "RadioButton.font"};
        for (String key : fontKeys) {
            UIManager.put(key, FONT_BASE);
        }
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("Button.select", PRIMARY_LIGHT);
    }

    // ---- Hàm dựng component

    public static RoundedButton primaryButton(String text) {
        return new RoundedButton(text, RoundedButton.Style.PRIMARY);
    }

    public static RoundedButton secondaryButton(String text) {
        return new RoundedButton(text, RoundedButton.Style.SECONDARY);
    }

    public static RoundedButton dangerButton(String text) {
        return new RoundedButton(text, RoundedButton.Style.DANGER);
    }

    public static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        styleInput(field);
        return field;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        styleInput(field);
        return field;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITLE);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_HEADING);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BOLD);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BASE);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    /** Tạo ô nhập liệu viền bo, đổi màu viền khi được focus. */
    public static void styleInput(final JTextComponent field) {
        field.setFont(FONT_BASE);
        field.setForeground(TEXT);
        field.setBackground(BACKGROUND);
        field.setCaretColor(PRIMARY);
        final Border normal = inputBorder(BORDER);
        final Border focused = inputBorder(PRIMARY);
        field.setBorder(normal);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(focused);
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(normal);
            }
        });
    }

    private static Border inputBorder(Color color) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }
}

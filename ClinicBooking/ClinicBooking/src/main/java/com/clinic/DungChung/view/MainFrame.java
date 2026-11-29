package com.clinic.DungChung.view;

import com.clinic.DungChung.view.component.ContentPanel;
import com.clinic.DungChung.view.component.MenuItem;
import com.clinic.DungChung.view.component.SidebarPanel;
import com.clinic.DungChung.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Cửa sổ chính sau đăng nhập: sidebar bên trái, thanh tiêu đề phía trên và khu vực nội dung (CardLayout).
 * Dùng chung cho cả ba vai trò; menu và các panel do MainController cung cấp.
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final SidebarPanel sidebar = new SidebarPanel();
    private final JLabel pageTitle = new JLabel();
    private final JLabel userLabel = new JLabel();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);
    private final Map<String, ContentPanel> panels = new HashMap<>();

    public MainFrame() {
        super("Hệ thống đặt lịch khám bệnh - Phòng khám tư nhân");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar, BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.add(buildHeader(), BorderLayout.NORTH);
        contentArea.setBackground(Theme.SURFACE);
        right.add(contentArea, BorderLayout.CENTER);
        root.add(right, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BACKGROUND);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 28, 14, 28)));
        pageTitle.setFont(Theme.FONT_HEADING);
        pageTitle.setForeground(Theme.TEXT);
        userLabel.setFont(Theme.FONT_BASE);
        userLabel.setForeground(Theme.TEXT_MUTED);
        header.add(pageTitle, BorderLayout.WEST);
        header.add(userLabel, BorderLayout.EAST);
        return header;
    }

    // ------------------------------------------------------------ API cho Controller

    public void setMenuItems(List<MenuItem> items) {
        sidebar.setMenuItems(items);
    }

    public void setUserInfo(String fullName, String roleText) {
        userLabel.setText(fullName + "  |  " + roleText);
    }

    public void setOnMenuSelected(Consumer<String> listener) {
        sidebar.setOnMenuSelected(listener);
    }

    public void setOnLogout(Runnable listener) {
        sidebar.setOnLogout(listener);
    }

    public boolean hasContent(String key) {
        return panels.containsKey(key);
    }

    public void addContent(String key, ContentPanel panel) {
        panels.put(key, panel);
        contentArea.add(panel, key);
    }

    /** Hiển thị panel đã thêm theo khóa, cập nhật tiêu đề, đánh dấu menu và gọi onShow(). */
    public void showContent(String key) {
        ContentPanel panel = panels.get(key);
        if (panel == null) {
            return;
        }
        cardLayout.show(contentArea, key);
        pageTitle.setText(panel.getTitle());
        sidebar.setSelected(key);
        panel.onShow();
    }

    public boolean confirm(String message, String title) {
        return JOptionPane.showConfirmDialog(this, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

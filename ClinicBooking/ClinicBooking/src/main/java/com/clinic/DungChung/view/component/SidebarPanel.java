package com.clinic.DungChung.view.component;

import com.clinic.DungChung.view.theme.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Thanh menu bên trái: tên hệ thống, danh sách chức năng theo vai trò và nút đăng xuất.
 */
public class SidebarPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int WIDTH = 250;

    private final JPanel menuContainer = new JPanel();
    private final Map<String, SidebarButton> buttons = new LinkedHashMap<>();
    private final SidebarButton logoutButton = new SidebarButton("Đăng xuất");

    private Consumer<String> onMenuSelected = key -> { };
    private Runnable onLogout = () -> { };

    public SidebarPanel() {
        setLayout(new java.awt.BorderLayout());
        setBackground(Theme.SIDEBAR_BG);
        setPreferredSize(new Dimension(WIDTH, 0));

        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(24, 20, 24, 20));
        JLabel brandTitle = new JLabel("PHÒNG KHÁM TƯ NHÂN");
        brandTitle.setForeground(Color.WHITE);
        brandTitle.setFont(Theme.FONT_BOLD);
        JLabel brandSub = new JLabel("Hệ thống đặt lịch khám bệnh");
        brandSub.setForeground(new Color(0xB9D3F5));
        brandSub.setFont(Theme.FONT_SMALL);
        brand.add(brandTitle);
        brand.add(Box.createVerticalStrut(4));
        brand.add(brandSub);
        add(brand, java.awt.BorderLayout.NORTH);

        menuContainer.setLayout(new BoxLayout(menuContainer, BoxLayout.Y_AXIS));
        menuContainer.setOpaque(false);
        add(menuContainer, java.awt.BorderLayout.CENTER);

        JPanel bottom = new JPanel(new java.awt.BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(8, 0, 16, 0));
        logoutButton.addActionListener(e -> onLogout.run());
        bottom.add(logoutButton, java.awt.BorderLayout.CENTER);
        add(bottom, java.awt.BorderLayout.SOUTH);
    }

    public void setOnMenuSelected(Consumer<String> listener) {
        this.onMenuSelected = listener;
    }

    public void setOnLogout(Runnable listener) {
        this.onLogout = listener;
    }

    /** Dựng lại danh sách menu. */
    public void setMenuItems(List<MenuItem> items) {
        menuContainer.removeAll();
        buttons.clear();
        for (MenuItem item : items) {
            final String key = item.getKey();
            SidebarButton button = new SidebarButton(item.getTitle());
            button.addActionListener(e -> onMenuSelected.accept(key));
            buttons.put(key, button);
            menuContainer.add(button);
        }
        menuContainer.add(Box.createVerticalGlue());
        menuContainer.revalidate();
        menuContainer.repaint();
    }

    /** Đánh dấu mục đang chọn. */
    public void setSelected(String key) {
        for (Map.Entry<String, SidebarButton> entry : buttons.entrySet()) {
            entry.getValue().setSelectedItem(entry.getKey().equals(key));
        }
    }

    /** Nút menu tự vẽ: nền đậm khi chọn, sáng nhẹ khi rê chuột. */
    private static final class SidebarButton extends JButton {

        private static final long serialVersionUID = 1L;
        private boolean selectedItem;

        SidebarButton(String text) {
            super(text);
            setFont(Theme.FONT_BASE);
            setForeground(Color.WHITE);
            setHorizontalAlignment(LEFT);
            setBorder(new EmptyBorder(0, 24, 0, 16));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setPreferredSize(new Dimension(WIDTH, 46));
            setAlignmentX(LEFT_ALIGNMENT);
        }

        void setSelectedItem(boolean selected) {
            this.selectedItem = selected;
            setFont(selected ? Theme.FONT_BOLD : Theme.FONT_BASE);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selectedItem) {
                g2.setColor(Theme.SIDEBAR_SELECTED);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, 4, getHeight());
            } else if (getModel().isRollover()) {
                g2.setColor(Theme.SIDEBAR_HOVER);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}

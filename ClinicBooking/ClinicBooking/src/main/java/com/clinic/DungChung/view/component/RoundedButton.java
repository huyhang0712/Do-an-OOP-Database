package com.clinic.DungChung.view.component;

import com.clinic.DungChung.view.theme.Theme;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Nút bo góc tự vẽ, đồng nhất trên mọi Look and Feel.
 */
public class RoundedButton extends JButton {

    private static final long serialVersionUID = 1L;

    public enum Style { PRIMARY, SECONDARY, DANGER }

    private static final int ARC = 10;

    private final Style style;

    public RoundedButton(String text, Style style) {
        super(text);
        this.style = style;
        setFont(Theme.FONT_BOLD);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setForeground(style == Style.SECONDARY ? Theme.PRIMARY : Color.WHITE);
        setPreferredSize(new Dimension(Math.max(100, getPreferredSize().width + 24), 40));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fill = fillColor();
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        if (style == Style.SECONDARY) {
            g2.setColor(isEnabled() ? Theme.PRIMARY : Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    private Color fillColor() {
        if (!isEnabled()) {
            return style == Style.SECONDARY ? Theme.BACKGROUND : new Color(0xA9B7CC);
        }
        boolean pressed = getModel().isPressed();
        boolean hover = getModel().isRollover();
        switch (style) {
            case SECONDARY:
                return pressed || hover ? Theme.PRIMARY_LIGHT : Theme.BACKGROUND;
            case DANGER:
                return pressed ? new Color(0xA93030) : hover ? new Color(0xBF3C3C) : Theme.DANGER;
            default:
                return pressed ? Theme.PRIMARY_DARK : hover ? new Color(0x185FC0) : Theme.PRIMARY;
        }
    }
}

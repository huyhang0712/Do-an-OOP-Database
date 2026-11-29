package com.clinic.DungChung.view.component;

import com.clinic.DungChung.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Màn hình tạm cho chức năng chưa xây dựng. Sẽ được thay bằng panel thật ở các bước sau.
 */
public class PlaceholderPanel extends ContentPanel {

    private static final long serialVersionUID = 1L;

    public PlaceholderPanel(String title) {
        super(title);
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.BACKGROUND);
        card.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true));

        JLabel heading = new JLabel(title, SwingConstants.CENTER);
        heading.setFont(Theme.FONT_HEADING);
        heading.setForeground(Theme.PRIMARY);

        JLabel note = new JLabel("Chức năng này đang được phát triển.", SwingConstants.CENTER);
        note.setFont(Theme.FONT_BASE);
        note.setForeground(Theme.TEXT_MUTED);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(heading, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(note, gbc);
        getBody().add(card, BorderLayout.CENTER);
    }
}

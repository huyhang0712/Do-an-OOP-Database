package com.clinic.DungChung.view.component;

import com.clinic.DungChung.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;

/** Hộp thoại biểu mẫu dùng chung: FormPanel + dòng báo lỗi + nút Lưu/Hủy. Controller đăng ký sự kiện cho nút Lưu. */
public class FormDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private final FormPanel form = new FormPanel();
    private final JLabel lbError = new JLabel(" ");
    private final RoundedButton btnSave = Theme.primaryButton("Lưu");
    private final RoundedButton btnCancel = Theme.secondaryButton("Hủy");

    public FormDialog(Window owner, String title, String saveText) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        btnSave.setText(saveText);
        lbError.setForeground(Theme.DANGER);
        lbError.setFont(Theme.FONT_SMALL);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnCancel);
        buttons.add(btnSave);
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(lbError, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        root.add(Theme.heading(title), BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(btnSave);
        btnCancel.addActionListener(e -> dispose());
    }

    public FormPanel form() {
        return form;
    }

    public RoundedButton getSaveButton() {
        return btnSave;
    }

    public void setError(String message) {
        String text = message == null || message.isEmpty() ? " " : message;
        lbError.setText("<html><div style='width:360px'>" + text.replace("<", "&lt;") + "</div></html>");
        pack();
    }

    public void setBusy(boolean busy) {
        btnSave.setEnabled(!busy);
    }

    /** Gọi sau khi đã thêm xong các dòng vào form. */
    public void open() {
        pack();
        setMinimumSize(new java.awt.Dimension(460, getHeight()));
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }
}

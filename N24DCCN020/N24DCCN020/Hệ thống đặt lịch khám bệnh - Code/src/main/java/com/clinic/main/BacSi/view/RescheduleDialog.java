package com.clinic.main.BacSi.view;

import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.component.TableFactory;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BacSi.model.DoctorAppointment;
import com.clinic.main.BacSi.model.ScheduleSummary;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

/**
 * Hộp thoại bác sĩ dời lịch hẹn: chọn ca còn chỗ của chính mình, nhập lý do và xác nhận.
 */
public class RescheduleDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel model = TableFactory.readOnlyModel("Ngày", "Bắt đầu", "Kết thúc", "Đã đặt / Tối đa");
    private final JTable table = TableFactory.create(model);
    private final JTextArea taReason = new JTextArea(3, 30);
    private final RoundedButton btnConfirm = Theme.primaryButton("Xác nhận dời lịch");
    private final RoundedButton btnClose = Theme.secondaryButton("Đóng");

    private List<ScheduleSummary> slots = new ArrayList<>();

    public RescheduleDialog(Window owner, DoctorAppointment current) {
        super(owner, "Dời lịch hẹn", ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.setBackground(Theme.BACKGROUND);

        root.add(Theme.heading("Lịch hiện tại: " + current.getPatientName() + " - "
                + Format.dateTime(current.getStart())), BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("Ca còn chỗ của bạn"));
        sp.setPreferredSize(new Dimension(520, 200));
        root.add(sp, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(Theme.fieldLabel("Lý do dời lịch (bắt buộc)"), BorderLayout.NORTH);
        taReason.setLineWrap(true);
        taReason.setWrapStyleWord(true);
        taReason.setFont(Theme.FONT_BASE);
        bottom.add(new JScrollPane(taReason), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnClose);
        buttons.add(btnConfirm);
        bottom.add(buttons, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);

        btnClose.addActionListener(e -> dispose());
        setContentPane(root);
        pack();
        setLocationRelativeTo(owner);
    }

    public void setSlots(List<ScheduleSummary> newSlots) {
        slots = newSlots;
        model.setRowCount(0);
        for (ScheduleSummary s : newSlots) {
            model.addRow(new Object[]{Format.date(s.getSchedule().getWorkDate()),
                    Format.time(s.getSchedule().getStartTime()), Format.time(s.getSchedule().getEndTime()),
                    s.getBooked() + " / " + s.getSchedule().getMaxPatients()});
        }
    }

    public ScheduleSummary getSelectedSlot() {
        int row = table.getSelectedRow();
        return row < 0 || row >= slots.size() ? null : slots.get(row);
    }

    public String getReason() {
        return taReason.getText();
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.WARNING_MESSAGE);
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public RoundedButton getConfirmButton() {
        return btnConfirm;
    }
}

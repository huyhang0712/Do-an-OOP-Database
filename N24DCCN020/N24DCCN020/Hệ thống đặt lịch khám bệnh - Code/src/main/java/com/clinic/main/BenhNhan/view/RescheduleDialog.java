package com.clinic.main.BenhNhan.view;

import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.DateField;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.component.TableFactory;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BenhNhan.model.AppointmentInfo;
import com.clinic.main.BenhNhan.model.ScheduleSlot;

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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Hộp thoại dời lịch: chọn ngày mới, chọn ca còn chỗ của cùng bác sĩ, nhập lý do và xác nhận.
 */
public class RescheduleDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final DateField dateField = new DateField(LocalDate.now());
    private final RoundedButton btnFind = Theme.secondaryButton("Tìm ca trống");
    private final DefaultTableModel model = TableFactory.readOnlyModel("Ngày", "Bắt đầu", "Kết thúc", "Còn trống");
    private final JTable table = TableFactory.create(model);
    private final JTextArea taReason = new JTextArea(3, 30);
    private final RoundedButton btnConfirm = Theme.primaryButton("Xác nhận dời lịch");
    private final RoundedButton btnClose = Theme.secondaryButton("Đóng");

    private List<ScheduleSlot> slots = new ArrayList<>();

    public RescheduleDialog(Window owner, AppointmentInfo current) {
        super(owner, "Dời lịch hẹn", ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.setBackground(Theme.BACKGROUND);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(Theme.heading("Lịch hiện tại: " + current.getDoctorName() + " - "
                + Format.dateTime(current.getStart())), BorderLayout.NORTH);
        JPanel find = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        find.setOpaque(false);
        find.add(Theme.fieldLabel("Ngày khám mới"));
        dateField.setPreferredSize(new Dimension(130, 36));
        find.add(dateField);
        find.add(btnFind);
        top.add(find, BorderLayout.CENTER);
        root.add(top, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("Ca còn chỗ của bác sĩ " + current.getDoctorName()));
        sp.setPreferredSize(new Dimension(520, 160));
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

    public void setSlots(List<ScheduleSlot> newSlots) {
        slots = newSlots;
        model.setRowCount(0);
        for (ScheduleSlot s : newSlots) {
            model.addRow(new Object[]{Format.date(s.getSchedule().getWorkDate()),
                    Format.time(s.getSchedule().getStartTime()), Format.time(s.getSchedule().getEndTime()),
                    s.getRemaining()});
        }
    }

    public ScheduleSlot getSelectedSlot() {
        int row = table.getSelectedRow();
        return row < 0 || row >= slots.size() ? null : slots.get(row);
    }

    public LocalDate getDate() {
        return dateField.getDate();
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

    public RoundedButton getFindButton() {
        return btnFind;
    }

    public RoundedButton getConfirmButton() {
        return btnConfirm;
    }
}

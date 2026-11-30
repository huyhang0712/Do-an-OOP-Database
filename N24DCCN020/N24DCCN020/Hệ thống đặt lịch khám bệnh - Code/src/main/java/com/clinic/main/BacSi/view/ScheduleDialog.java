package com.clinic.main.BacSi.view;

import com.clinic.DungChung.view.component.DateField;
import com.clinic.DungChung.view.component.FormPanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BacSi.model.ScheduleSummary;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

/**
 * Hộp thoại thêm hoặc sửa một ca làm việc: ngày, giờ bắt đầu, giờ kết thúc và số bệnh nhân tối đa.
 */
public class ScheduleDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final DateField dateField;
    private final JSpinner startSpinner;
    private final JSpinner endSpinner;
    private final JSpinner maxSpinner;
    private final RoundedButton btnSave = Theme.primaryButton("Lưu ca");
    private final RoundedButton btnClose = Theme.secondaryButton("Đóng");

    /** @param existing ca cần sửa; null khi thêm ca mới */
    public ScheduleDialog(Window owner, ScheduleSummary existing) {
        super(owner, existing == null ? "Thêm ca làm việc" : "Sửa ca làm việc", ModalityType.APPLICATION_MODAL);
        boolean creating = existing == null;
        dateField = new DateField(creating ? LocalDate.now().plusDays(1) : existing.getSchedule().getWorkDate());
        startSpinner = timeSpinner(creating ? LocalTime.of(8, 0) : existing.getSchedule().getStartTime());
        endSpinner = timeSpinner(creating ? LocalTime.of(12, 0) : existing.getSchedule().getEndTime());
        maxSpinner = new JSpinner(new SpinnerNumberModel(creating ? 10 : existing.getSchedule().getMaxPatients(), 1, 500, 1));
        maxSpinner.setFont(Theme.FONT_BASE);
        dateField.setPreferredSize(new Dimension(160, 36));
        startSpinner.setPreferredSize(new Dimension(160, 36));
        endSpinner.setPreferredSize(new Dimension(160, 36));
        maxSpinner.setPreferredSize(new Dimension(160, 36));

        FormPanel form = new FormPanel();
        form.addRow("Ngày làm việc", dateField);
        form.addRow("Giờ bắt đầu", startSpinner);
        form.addRow("Giờ kết thúc", endSpinner);
        form.addRow("Số bệnh nhân tối đa", maxSpinner);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnClose);
        buttons.add(btnSave);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        root.add(Theme.heading(creating ? "Thêm ca làm việc" : "Sửa ca làm việc"), BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        btnClose.addActionListener(e -> dispose());
        setContentPane(root);
        pack();
        setLocationRelativeTo(owner);
    }

    private static JSpinner timeSpinner(LocalTime time) {
        Date date = Date.from(time.atDate(LocalDate.now()).atZone(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(date, null, null, Calendar.MINUTE));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "HH:mm"));
        spinner.setFont(Theme.FONT_BASE);
        return spinner;
    }

    private static LocalTime toTime(JSpinner spinner) {
        return ((Date) spinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalTime()
                .withSecond(0).withNano(0);
    }

    public LocalDate getDate() {
        return dateField.getDate();
    }

    public LocalTime getStartTime() {
        return toTime(startSpinner);
    }

    public LocalTime getEndTime() {
        return toTime(endSpinner);
    }

    public int getMaxPatients() {
        return ((Number) maxSpinner.getValue()).intValue();
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.WARNING_MESSAGE);
    }

    public RoundedButton getSaveButton() {
        return btnSave;
    }
}

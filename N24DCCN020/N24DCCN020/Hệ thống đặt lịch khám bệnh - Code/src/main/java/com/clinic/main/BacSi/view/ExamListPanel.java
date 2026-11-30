package com.clinic.main.BacSi.view;

import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.DateField;
import com.clinic.DungChung.view.component.ReloadablePanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.component.TableFactory;
import com.clinic.DungChung.view.component.WrapLayout;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BacSi.model.DoctorAppointment;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình danh sách bệnh nhân cần khám của bác sĩ: bắt đầu khám, ghi phiếu khám, kê và in đơn thuốc,
 * hoàn thành lượt khám, dời hoặc hủy lịch.
 */
public class ExamListPanel extends ReloadablePanel {

    private static final long serialVersionUID = 1L;

    private final DateField fromField = new DateField(LocalDate.now());
    private final DateField toField = new DateField(LocalDate.now().plusDays(6));
    private final DefaultTableModel model = TableFactory.readOnlyModel(
            "Mã lịch", "Ngày", "Giờ", "Bệnh nhân", "SĐT", "Lý do khám", "Trạng thái", "Phiếu khám");
    private final JTable table = TableFactory.create(model);
    private final RoundedButton btnSearch = Theme.secondaryButton("Tra cứu");
    private final RoundedButton btnStart = Theme.primaryButton("Bắt đầu khám");
    private final RoundedButton btnRecord = Theme.secondaryButton("Phiếu khám");
    private final RoundedButton btnPrescription = Theme.secondaryButton("Kê đơn thuốc");
    private final RoundedButton btnComplete = Theme.primaryButton("Hoàn thành lượt khám");
    private final RoundedButton btnReschedule = Theme.secondaryButton("Dời lịch");
    private final RoundedButton btnCancel = Theme.dangerButton("Hủy lịch");
    private final RoundedButton btnPatient = Theme.secondaryButton("Hồ sơ bệnh nhân");

    private List<DoctorAppointment> appointments = new ArrayList<>();

    public ExamListPanel() {
        super("Danh sách bệnh nhân");
        TableFactory.setColumnWidths(table, 60, 90, 110, 150, 100, 200, 90, 80);
        fromField.setPreferredSize(new Dimension(130, 36));
        toField.setPreferredSize(new Dimension(130, 36));
        getBody().setLayout(new BorderLayout(0, 10));

        JPanel filters = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        filters.setOpaque(false);
        filters.add(Theme.fieldLabel("Từ ngày"));
        filters.add(fromField);
        filters.add(Theme.fieldLabel("Đến ngày"));
        filters.add(toField);
        filters.add(btnSearch);
        filters.add(quickButton("Hôm nay", 0, false));
        filters.add(quickButton("Tuần này", 0, true));
        filters.add(quickButton("7 ngày tới", 6, false));
        filters.add(Theme.mutedLabel("Hiển thị các lịch \"Đã xác nhận\" và \"Đang khám\" trong khoảng ngày đã chọn."));
        getBody().add(filters, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        getBody().add(sp, BorderLayout.CENTER);

        JPanel actions = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        actions.setOpaque(false);
        actions.add(btnStart);
        actions.add(btnRecord);
        actions.add(btnPrescription);
        actions.add(btnComplete);
        actions.add(btnReschedule);
        actions.add(btnCancel);
        actions.add(btnPatient);
        getBody().add(actions, BorderLayout.SOUTH);
    }

    public void setAppointments(List<DoctorAppointment> list) {
        appointments = list;
        model.setRowCount(0);
        for (DoctorAppointment a : list) {
            model.addRow(new Object[]{a.getAppointmentId(), Format.date(a.getWorkDate()),
                    Format.time(a.getStartTime()) + " - " + Format.time(a.getEndTime()), a.getPatientName(),
                    Format.nz(a.getPhone()), Format.nz(a.getReason()), a.getStatus().getDbValue(),
                    a.hasRecord() ? "Đã lưu" : "Chưa có"});
        }
    }

    public DoctorAppointment getSelected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= appointments.size() ? null : appointments.get(row);
    }

    /** Nút lọc nhanh: đặt khoảng ngày rồi tra cứu. weekOfToday=true: từ thứ Hai đến Chủ nhật của tuần hiện tại. */
    private RoundedButton quickButton(String text, int plusDays, boolean weekOfToday) {
        RoundedButton b = Theme.secondaryButton(text);
        b.addActionListener(e -> {
            LocalDate today = LocalDate.now();
            if (weekOfToday) {
                fromField.setDate(today.with(java.time.DayOfWeek.MONDAY));
                toField.setDate(today.with(java.time.DayOfWeek.SUNDAY));
            } else {
                fromField.setDate(today);
                toField.setDate(today.plusDays(plusDays));
            }
            btnSearch.doClick();
        });
        return b;
    }

    public LocalDate getFrom() {
        return fromField.getDate();
    }

    public LocalDate getTo() {
        return toField.getDate();
    }

    /** Hỏi lý do (bắt buộc). Trả null nếu người dùng bấm Hủy bỏ. */
    public String askReason(String title, String prompt) {
        JTextArea area = new JTextArea(4, 32);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Theme.FONT_BASE);
        JPanel box = new JPanel(new BorderLayout(0, 6));
        box.add(Theme.fieldLabel(prompt), BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(380, 100));
        box.add(sp, BorderLayout.CENTER);
        int result = JOptionPane.showConfirmDialog(this, box, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        return result == JOptionPane.OK_OPTION ? area.getText() : null;
    }

    public RoundedButton getSearchButton() {
        return btnSearch;
    }

    public RoundedButton getStartButton() {
        return btnStart;
    }

    public RoundedButton getRecordButton() {
        return btnRecord;
    }

    public RoundedButton getPrescriptionButton() {
        return btnPrescription;
    }

    public RoundedButton getCompleteButton() {
        return btnComplete;
    }

    public RoundedButton getRescheduleButton() {
        return btnReschedule;
    }

    public RoundedButton getCancelButton() {
        return btnCancel;
    }

    public RoundedButton getPatientButton() {
        return btnPatient;
    }
}

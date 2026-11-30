package com.clinic.main.BenhNhan.view;

import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.ReloadablePanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.component.TableFactory;
import com.clinic.DungChung.view.component.WrapLayout;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BenhNhan.model.AppointmentInfo;
import com.clinic.main.BenhNhan.model.AppointmentServiceLine;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình quản lý lịch hẹn của bệnh nhân: xem danh sách, hủy lịch, dời lịch.
 */
public class MyAppointmentsPanel extends ReloadablePanel {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel model = TableFactory.readOnlyModel(
            "Mã", "Bác sĩ", "Chuyên khoa", "Ngày", "Giờ", "Trạng thái", "Chi phí dự kiến", "Lý do khám");
    private final JTable table = TableFactory.create(model);
    private final RoundedButton btnRefresh = Theme.secondaryButton("Làm mới");
    private final RoundedButton btnDetail = Theme.secondaryButton("Xem chi tiết");
    private final RoundedButton btnCancel = Theme.dangerButton("Hủy lịch");
    private final RoundedButton btnReschedule = Theme.primaryButton("Dời lịch");

    private List<AppointmentInfo> appointments = new ArrayList<>();

    public MyAppointmentsPanel() {
        super("Lịch hẹn của tôi");
        TableFactory.setColumnWidths(table, 40, 120, 130, 90, 120, 100, 110, 170);
        getBody().setLayout(new BorderLayout(0, 10));
        JPanel actions = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        actions.setOpaque(false);
        actions.add(btnRefresh);
        actions.add(btnDetail);
        actions.add(btnReschedule);
        actions.add(btnCancel);
        actions.add(Theme.mutedLabel("Chỉ hủy/dời được lịch ở trạng thái \"Đã xác nhận\"."));
        getBody().add(actions, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        getBody().add(sp, BorderLayout.CENTER);

        // Nhấp đúp vào một dòng để xem chi tiết lịch hẹn
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    btnDetail.doClick();
                }
            }
        });
    }

    public void setAppointments(List<AppointmentInfo> list) {
        appointments = list;
        model.setRowCount(0);
        for (AppointmentInfo a : list) {
            model.addRow(new Object[]{a.getAppointmentId(), a.getDoctorName(), a.getSpecialtyName(),
                    Format.date(a.getWorkDate()), Format.time(a.getStartTime()) + " - " + Format.time(a.getEndTime()),
                    a.getStatus().getDbValue(), Format.money(a.getEstCost()), Format.nz(a.getReason())});
        }
    }

    public AppointmentInfo getSelected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= appointments.size() ? null : appointments.get(row);
    }

    /** Hiển thị đầy đủ thông tin một lịch hẹn, gồm các dịch vụ đã chọn. */
    public void showDetail(AppointmentInfo a, List<AppointmentServiceLine> services) {
        StringBuilder sb = new StringBuilder();
        sb.append("Mã lịch hẹn: ").append(a.getAppointmentId()).append('\n');
        sb.append("Bác sĩ: ").append(a.getDoctorName()).append('\n');
        sb.append("Chuyên khoa: ").append(a.getSpecialtyName()).append('\n');
        sb.append("Thời gian: ").append(Format.date(a.getWorkDate())).append(", ")
                .append(Format.time(a.getStartTime())).append(" - ").append(Format.time(a.getEndTime())).append('\n');
        sb.append("Trạng thái: ").append(a.getStatus().getDbValue()).append('\n');
        sb.append("Lý do khám: ").append(Format.nz(a.getReason())).append("\n\n");
        sb.append("Dịch vụ đã chọn:\n");
        if (services.isEmpty()) {
            sb.append("  (không có)\n");
        }
        for (AppointmentServiceLine s : services) {
            sb.append("  - ").append(s.getServiceName()).append(": ").append(Format.money(s.getUnitPrice())).append('\n');
        }
        sb.append("\nChi phí dự kiến: ").append(Format.money(a.getEstCost()));
        if (a.getNote() != null && !a.getNote().trim().isEmpty()) {
            sb.append("\n\nGhi chú: ").append(a.getNote().trim());
        }
        JTextArea area = new JTextArea(sb.toString(), 14, 40);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Theme.FONT_BASE);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Chi tiết lịch hẹn", JOptionPane.PLAIN_MESSAGE);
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

    public RoundedButton getRefreshButton() {
        return btnRefresh;
    }

    public RoundedButton getDetailButton() {
        return btnDetail;
    }

    public RoundedButton getCancelButton() {
        return btnCancel;
    }

    public RoundedButton getRescheduleButton() {
        return btnReschedule;
    }
}

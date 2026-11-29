package com.clinic.main.QuanTri.view;

import com.clinic.DungChung.view.component.Choice;
import com.clinic.DungChung.view.component.DateField;
import com.clinic.DungChung.view.component.ReloadablePanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.component.TableFactory;
import com.clinic.DungChung.view.component.WrapLayout;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.QuanTri.model.StatTable;
import com.clinic.main.QuanTri.model.Statistics;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;

/** Thống kê lịch hẹn, bệnh nhân và lượt khám theo khoảng ngày. */
public class StatisticsPanel extends ReloadablePanel {
    private static final long serialVersionUID = 1L;

    private final DateField from = new DateField(LocalDate.now().withDayOfMonth(1));
    private final DateField to = new DateField(LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()));
    private final JComboBox<Choice<String>> groupBy = new JComboBox<>();
    private final RoundedButton btnView = Theme.primaryButton("Xem thống kê");
    private final JLabel lbSummary = Theme.mutedLabel(" ");
    private final JLabel lbPatients = Theme.mutedLabel(" ");
    private final JTable tblPeriod = TableFactory.create(TableFactory.readOnlyModel("Kỳ"));
    private final JTable tblDoctor = TableFactory.create(TableFactory.readOnlyModel("Bác sĩ"));
    private final JTable tblSpecialty = TableFactory.create(TableFactory.readOnlyModel("Chuyên khoa"));

    public StatisticsPanel() {
        super("Thống kê");
        groupBy.setFont(Theme.FONT_BASE);
        groupBy.addItem(new Choice<>("Theo ngày", "DAY"));
        groupBy.addItem(new Choice<>("Theo tuần", "WEEK"));
        groupBy.addItem(new Choice<>("Theo tháng", "MONTH"));

        JPanel filters = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        filters.setOpaque(false);
        filters.add(Theme.fieldLabel("Từ ngày"));
        filters.add(from);
        filters.add(Theme.fieldLabel("Đến ngày"));
        filters.add(to);
        filters.add(groupBy);
        filters.add(btnView);

        JPanel summary = new JPanel(new BorderLayout());
        summary.setOpaque(false);
        lbSummary.setFont(Theme.FONT_BOLD);
        lbSummary.setForeground(Theme.TEXT);
        lbPatients.setFont(Theme.FONT_BOLD);
        lbPatients.setForeground(Theme.TEXT);
        summary.add(lbSummary, BorderLayout.NORTH);
        summary.add(lbPatients, BorderLayout.SOUTH);
        summary.setBorder(BorderFactory.createEmptyBorder(0, 4, 8, 0));

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(filters, BorderLayout.NORTH);
        north.add(summary, BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BASE);
        tabs.addTab("Lịch hẹn theo kỳ", scroll(tblPeriod));
        tabs.addTab("Lượt khám theo bác sĩ", scroll(tblDoctor));
        tabs.addTab("Theo chuyên khoa", scroll(tblSpecialty));
        getBody().add(north, BorderLayout.NORTH);
        getBody().add(tabs, BorderLayout.CENTER);
    }

    private static JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        return sp;
    }

    public LocalDate getFrom() { return from.getDate(); }
    public LocalDate getTo() { return to.getDate(); }

    public String getGroupBy() {
        @SuppressWarnings("unchecked")
        Choice<String> c = (Choice<String>) groupBy.getSelectedItem();
        return c.getValue();
    }

    public RoundedButton getViewButton() { return btnView; }

    public void show(Statistics s) {
        fill(tblPeriod, s.appointmentsByPeriod);
        fill(tblDoctor, s.visitsByDoctor);
        fill(tblSpecialty, s.visitsBySpecialty);
        lbSummary.setText("Lịch hẹn: " + s.totalAppointments + "   |   Hoàn thành: " + s.totalCompleted
                + "   |   Đã hủy: " + s.totalCancelled
                + (s.totalAppointments == 0 ? "   (không có lịch hẹn trong khoảng này)" : ""));
        lbPatients.setText("Tổng số bệnh nhân trong hệ thống: " + s.totalPatientsAll
                + "   |   Bệnh nhân đã khám trong khoảng: " + s.patientsExamined);
    }

    private void fill(JTable table, StatTable data) {
        DefaultTableModel m = TableFactory.readOnlyModel(data.columns);
        for (Object[] r : data.rows) {
            m.addRow(r);
        }
        table.setModel(m);
    }
}

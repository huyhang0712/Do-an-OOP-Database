package com.clinic.main.BacSi.view;

import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.DateField;
import com.clinic.DungChung.view.component.ReloadablePanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.component.TableFactory;
import com.clinic.DungChung.view.component.WrapLayout;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BacSi.model.ScheduleSummary;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình lịch làm việc của bác sĩ: tra cứu theo khoảng ngày, thêm, sửa và xóa ca.
 */
public class DoctorSchedulePanel extends ReloadablePanel {

    private static final long serialVersionUID = 1L;

    private final DateField fromField = new DateField(LocalDate.now());
    private final DateField toField = new DateField(LocalDate.now().plusDays(60));
    private final RoundedButton btnSearch = Theme.secondaryButton("Tra cứu");
    private final RoundedButton btnAdd = Theme.primaryButton("Thêm ca");
    private final RoundedButton btnEdit = Theme.secondaryButton("Sửa ca");
    private final RoundedButton btnDelete = Theme.dangerButton("Xóa ca");
    private final DefaultTableModel model = TableFactory.readOnlyModel(
            "Mã ca", "Ngày", "Bắt đầu", "Kết thúc", "Đã đặt", "Tối đa", "Còn trống");
    private final JTable table = TableFactory.create(model);

    private List<ScheduleSummary> schedules = new ArrayList<>();

    public DoctorSchedulePanel() {
        super("Lịch làm việc");
        TableFactory.setColumnWidths(table, 60, 110, 90, 90, 80, 80, 90);
        fromField.setPreferredSize(new Dimension(130, 36));
        toField.setPreferredSize(new Dimension(130, 36));
        getBody().setLayout(new BorderLayout(0, 10));

        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setOpaque(false);
        JPanel filters = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        filters.setOpaque(false);
        filters.add(Theme.fieldLabel("Từ ngày"));
        filters.add(fromField);
        filters.add(Theme.fieldLabel("Đến ngày"));
        filters.add(toField);
        filters.add(btnSearch);
        top.add(filters, BorderLayout.NORTH);
        JPanel actions = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        actions.setOpaque(false);
        actions.add(btnAdd);
        actions.add(btnEdit);
        actions.add(btnDelete);
        actions.add(Theme.mutedLabel("Giờ hoạt động, thời lượng tối thiểu và hạn đăng ký ca theo cấu hình phòng khám."));
        top.add(actions, BorderLayout.SOUTH);
        getBody().add(top, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        getBody().add(sp, BorderLayout.CENTER);
    }

    public void setSchedules(List<ScheduleSummary> list) {
        schedules = list;
        model.setRowCount(0);
        for (ScheduleSummary s : list) {
            model.addRow(new Object[]{s.getSchedule().getScheduleId(), Format.date(s.getSchedule().getWorkDate()),
                    Format.time(s.getSchedule().getStartTime()), Format.time(s.getSchedule().getEndTime()),
                    s.getBooked(), s.getSchedule().getMaxPatients(), s.getRemaining()});
        }
    }

    public ScheduleSummary getSelected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= schedules.size() ? null : schedules.get(row);
    }

    public LocalDate getFrom() {
        return fromField.getDate();
    }

    public LocalDate getTo() {
        return toField.getDate();
    }

    public RoundedButton getSearchButton() {
        return btnSearch;
    }

    public RoundedButton getAddButton() {
        return btnAdd;
    }

    public RoundedButton getEditButton() {
        return btnEdit;
    }

    public RoundedButton getDeleteButton() {
        return btnDelete;
    }
}

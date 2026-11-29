package com.clinic.main.BacSi.view;

import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.ReloadablePanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.component.TableFactory;
import com.clinic.DungChung.view.component.WrapLayout;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BacSi.model.PatientSummary;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình lịch sử khám của bác sĩ: danh sách bệnh nhân đã có lịch hẹn với bác sĩ, mở hồ sơ và tiền sử khám.
 */
public class PatientHistoryPanel extends ReloadablePanel {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel model = TableFactory.readOnlyModel(
            "Mã BN", "Họ tên", "SĐT", "Email", "Ngày sinh", "Giới tính");
    private final JTable table = TableFactory.create(model);
    private final RoundedButton btnRefresh = Theme.secondaryButton("Làm mới");
    private final RoundedButton btnDetail = Theme.primaryButton("Xem hồ sơ và tiền sử khám");

    private List<PatientSummary> patients = new ArrayList<>();

    public PatientHistoryPanel() {
        super("Lịch sử khám");
        TableFactory.setColumnWidths(table, 60, 170, 110, 190, 100, 80);
        getBody().setLayout(new BorderLayout(0, 10));

        JPanel actions = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        actions.setOpaque(false);
        actions.add(btnRefresh);
        actions.add(btnDetail);
        actions.add(Theme.mutedLabel("Chỉ hiển thị bệnh nhân đã có lịch hẹn với bạn. Nhấp đúp một dòng để xem chi tiết."));
        getBody().add(actions, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        getBody().add(sp, BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    btnDetail.doClick();
                }
            }
        });
    }

    public void setPatients(List<PatientSummary> list) {
        patients = list;
        model.setRowCount(0);
        for (PatientSummary p : list) {
            model.addRow(new Object[]{p.getPatientId(), p.getFullName(), Format.nz(p.getPhone()),
                    Format.nz(p.getEmail()), Format.date(p.getDob()), Format.nz(p.getGender())});
        }
    }

    public PatientSummary getSelected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= patients.size() ? null : patients.get(row);
    }

    public RoundedButton getRefreshButton() {
        return btnRefresh;
    }

    public RoundedButton getDetailButton() {
        return btnDetail;
    }
}

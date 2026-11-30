package com.clinic.main.BacSi.view;

import com.clinic.DungChung.model.MedicalRecord;
import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.FormPanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.component.TableFactory;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BacSi.model.DoctorAppointment;
import com.clinic.main.BacSi.model.PatientSummary;
import com.clinic.main.BacSi.model.PatientVisit;
import com.clinic.main.BacSi.service.PatientRecordService;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;

/**
 * Hộp thoại xem hồ sơ một bệnh nhân và lịch sử các lần hẹn với bác sĩ (kèm nội dung phiếu khám). Chỉ xem, không sửa.
 */
public class PatientDetailDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel model = TableFactory.readOnlyModel(
            "Ngày khám", "Giờ", "Lý do khám", "Trạng thái", "Chẩn đoán");
    private final JTable table = TableFactory.create(model);
    private final JTextArea taResult = new JTextArea(6, 40);
    private final List<PatientVisit> visits;

    public PatientDetailDialog(Window owner, PatientRecordService.Detail detail) {
        super(owner, "Hồ sơ bệnh nhân - " + detail.getPatient().getFullName(), ModalityType.APPLICATION_MODAL);
        this.visits = detail.getVisits();
        PatientSummary p = detail.getPatient();

        FormPanel info = new FormPanel();
        info.addRow("Mã bệnh nhân", Theme.mutedLabel(String.valueOf(p.getPatientId())));
        info.addRow("Họ và tên", Theme.mutedLabel(Format.nz(p.getFullName())));
        info.addRow("Ngày sinh", Theme.mutedLabel(Format.date(p.getDob())));
        info.addRow("Giới tính", Theme.mutedLabel(Format.nz(p.getGender())));
        info.addRow("Số điện thoại", Theme.mutedLabel(Format.nz(p.getPhone())));
        info.addRow("Email", Theme.mutedLabel(Format.nz(p.getEmail())));
        info.addRow("Địa chỉ", Theme.mutedLabel(Format.nz(p.getAddress())));
        info.setBorder(BorderFactory.createTitledBorder("Thông tin bệnh nhân"));

        TableFactory.setColumnWidths(table, 100, 80, 220, 100, 220);
        for (PatientVisit v : visits) {
            DoctorAppointment a = v.getAppointment();
            model.addRow(new Object[]{Format.date(a.getWorkDate()), Format.time(a.getStartTime()),
                    Format.nz(a.getReason()), a.getStatus().getDbValue(),
                    v.getRecord() == null ? "" : Format.nz(v.getRecord().getDiagnosis())});
        }
        JScrollPane list = new JScrollPane(table);
        list.setBorder(BorderFactory.createTitledBorder("Các lần hẹn với bạn"));

        taResult.setEditable(false);
        taResult.setLineWrap(true);
        taResult.setWrapStyleWord(true);
        taResult.setFont(Theme.FONT_BASE);
        JScrollPane result = new JScrollPane(taResult);
        result.setBorder(BorderFactory.createTitledBorder("Phiếu khám"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, list, result);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        split.setPreferredSize(new Dimension(760, 340));

        RoundedButton btnClose = Theme.secondaryButton("Đóng");
        btnClose.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnClose);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        root.add(info, BorderLayout.NORTH);
        root.add(split, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showResult();
            }
        });
        showResult();
        setContentPane(root);
        pack();
        setLocationRelativeTo(owner);
    }

    private void showResult() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= visits.size()) {
            taResult.setText("Chọn một lần hẹn để xem phiếu khám.");
            return;
        }
        MedicalRecord r = visits.get(row).getRecord();
        if (r == null) {
            taResult.setText("Lần hẹn này chưa có phiếu khám được lưu.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        append(sb, "Triệu chứng", r.getSymptoms());
        append(sb, "Chỉ số sinh hiệu", r.getVitalSigns());
        append(sb, "Nhận xét lâm sàng", r.getClinicalNote());
        append(sb, "Chẩn đoán", r.getDiagnosis());
        append(sb, "Hướng điều trị", r.getTreatmentPlan());
        append(sb, "Kết quả xét nghiệm", r.getLabResults());
        taResult.setText(sb.toString());
        taResult.setCaretPosition(0);
    }

    private void append(StringBuilder sb, String label, String value) {
        if (value != null && !value.trim().isEmpty()) {
            sb.append(label).append(": ").append(value.trim()).append("\n\n");
        }
    }
}

package com.clinic.main.BenhNhan.view;

import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.ReloadablePanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.component.TableFactory;
import com.clinic.DungChung.view.component.WrapLayout;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BenhNhan.model.MedicalHistoryItem;
import com.clinic.main.BenhNhan.model.PrescriptionLine;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình xem lịch sử khám: danh sách các lần khám đã hoàn thành, kết quả khám và đơn thuốc; cho phép in đơn thuốc.
 */
public class MedicalHistoryPanel extends ReloadablePanel {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel historyModel =
            TableFactory.readOnlyModel("Ngày khám", "Giờ", "Bác sĩ", "Chuyên khoa", "Chẩn đoán");
    private final JTable historyTable = TableFactory.create(historyModel);
    private final JTextArea taResult = new JTextArea(8, 40);
    private final DefaultTableModel drugModel =
            TableFactory.readOnlyModel("Thuốc", "Số lượng", "Đơn vị", "Liều dùng", "Hướng dẫn");
    private final JTable drugTable = TableFactory.create(drugModel);
    private final RoundedButton btnRefresh = Theme.secondaryButton("Làm mới");

    private List<MedicalHistoryItem> items = new ArrayList<>();

    public MedicalHistoryPanel() {
        super("Lịch sử khám & đơn thuốc");
        getBody().setLayout(new BorderLayout(0, 10));

        JPanel actions = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        actions.setOpaque(false);
        actions.add(btnRefresh);
        actions.add(Theme.mutedLabel("Để xuất PDF, chọn máy in \"Microsoft Print to PDF\" / \"Save as PDF\" khi in."));
        getBody().add(actions, BorderLayout.NORTH);

        JScrollPane list = new JScrollPane(historyTable);
        list.setBorder(BorderFactory.createTitledBorder("Các lần khám đã hoàn thành"));

        taResult.setEditable(false);
        taResult.setLineWrap(true);
        taResult.setWrapStyleWord(true);
        taResult.setFont(Theme.FONT_BASE);
        JScrollPane result = new JScrollPane(taResult);
        result.setBorder(BorderFactory.createTitledBorder("Kết quả khám"));
        JScrollPane drugs = new JScrollPane(drugTable);
        drugs.setBorder(BorderFactory.createTitledBorder("Đơn thuốc"));
        JSplitPane detail = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, result, drugs);
        detail.setResizeWeight(0.45);
        detail.setBorder(null);

        JSplitPane main = new JSplitPane(JSplitPane.VERTICAL_SPLIT, list, detail);
        main.setResizeWeight(0.4);
        main.setBorder(null);
        getBody().add(main, BorderLayout.CENTER);

        historyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetail();
            }
        });
    }

    public void setItems(List<MedicalHistoryItem> list) {
        items = list;
        historyModel.setRowCount(0);
        for (MedicalHistoryItem m : list) {
            historyModel.addRow(new Object[]{Format.date(m.getWorkDate()), Format.time(m.getStartTime()),
                    m.getDoctorName(), m.getSpecialtyName(), Format.nz(m.getDiagnosis())});
        }
        showDetail();
    }

    public MedicalHistoryItem getSelected() {
        int row = historyTable.getSelectedRow();
        return row < 0 || row >= items.size() ? null : items.get(row);
    }

    private void showDetail() {
        drugModel.setRowCount(0);
        MedicalHistoryItem m = getSelected();
        if (m == null) {
            taResult.setText("Chọn một lần khám để xem chi tiết.");
            return;
        }
        if (m.getRecordId() <= 0) {
            taResult.setText("Lần khám này chưa có kết quả khám được lưu.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        append(sb, "Triệu chứng", m.getSymptoms());
        append(sb, "Chỉ số sinh hiệu", m.getVitalSigns());
        append(sb, "Nhận xét lâm sàng", m.getClinicalNote());
        append(sb, "Chẩn đoán", m.getDiagnosis());
        append(sb, "Hướng điều trị", m.getTreatmentPlan());
        append(sb, "Kết quả xét nghiệm", m.getLabResults());
        taResult.setText(sb.toString());
        taResult.setCaretPosition(0);
        for (PrescriptionLine l : m.getPrescriptionLines()) {
            drugModel.addRow(new Object[]{l.getMedicineName(), l.getQuantity(), Format.nz(l.getUnit()),
                    Format.nz(l.getDosage()), Format.nz(l.getInstruction())});
        }
    }

    private void append(StringBuilder sb, String label, String value) {
        if (value != null && !value.trim().isEmpty()) {
            sb.append(label).append(": ").append(value.trim()).append("\n\n");
        }
    }

    public RoundedButton getRefreshButton() {
        return btnRefresh;
    }

}

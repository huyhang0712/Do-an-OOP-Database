package com.clinic.main.BacSi.view;

import com.clinic.DungChung.model.Medicine;
import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.Choice;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.component.TableFactory;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BacSi.model.DoctorAppointment;
import com.clinic.main.BacSi.model.PrescriptionLine;
import com.clinic.main.BacSi.model.PrescriptionPrintData;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.ItemEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Hộp thoại lập đơn thuốc: tra cứu thuốc trong danh mục, thêm vào đơn kèm số lượng, liều dùng, hướng dẫn.
 * Nếu lượt khám đã có đơn thì nạp sẵn nội dung đơn; lưu sẽ thay toàn bộ các dòng thuốc.
 */
public class PrescriptionDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JTextField tfSearch = Theme.textField(16);
    private final RoundedButton btnFind = Theme.secondaryButton("Tìm thuốc");
    private final JComboBox<Choice<Medicine>> cbMedicine = new JComboBox<>();
    private final JSpinner spQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JTextField tfUnit = Theme.textField(10);
    private final JTextField tfDosage = Theme.textField(18);
    private final JTextField tfInstruction = Theme.textField(22);
    private final RoundedButton btnAddLine = Theme.primaryButton("Thêm vào đơn");
    private final DefaultTableModel model = TableFactory.readOnlyModel(
            "Thuốc", "Số lượng", "Đơn vị", "Liều dùng", "Hướng dẫn");
    private final JTable table = TableFactory.create(model);
    private final RoundedButton btnRemove = Theme.dangerButton("Xóa dòng đã chọn");
    private final JTextArea taNote = new JTextArea(2, 40);
    private final RoundedButton btnSave = Theme.primaryButton("Lưu đơn thuốc");
    private final RoundedButton btnClose = Theme.secondaryButton("Đóng");

    private final List<PrescriptionLine> lines = new ArrayList<>();

    /** @param existing đơn đã lưu để chỉnh sửa; null nếu chưa có đơn */
    public PrescriptionDialog(Window owner, DoctorAppointment appointment, PrescriptionPrintData existing) {
        super(owner, "Kê đơn thuốc", ModalityType.APPLICATION_MODAL);
        spQuantity.setFont(Theme.FONT_BASE);
        cbMedicine.setPreferredSize(new Dimension(360, 36));

        JPanel lookup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        lookup.setOpaque(false);
        lookup.add(Theme.fieldLabel("Tên thuốc / hoạt chất"));
        lookup.add(tfSearch);
        lookup.add(btnFind);
        lookup.add(cbMedicine);

        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        fields.setOpaque(false);
        spQuantity.setPreferredSize(new Dimension(80, 36));
        fields.add(Theme.fieldLabel("Số lượng"));
        fields.add(spQuantity);
        fields.add(Theme.fieldLabel("Đơn vị"));
        fields.add(tfUnit);
        fields.add(Theme.fieldLabel("Liều dùng"));
        fields.add(tfDosage);
        fields.add(Theme.fieldLabel("Hướng dẫn"));
        fields.add(tfInstruction);
        fields.add(btnAddLine);

        JPanel top = new JPanel(new GridLayout(0, 1));
        top.setOpaque(false);
        top.add(lookup);
        top.add(fields);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("Các thuốc trong đơn"));
        sp.setPreferredSize(new Dimension(820, 220));

        taNote.setLineWrap(true);
        taNote.setWrapStyleWord(true);
        taNote.setFont(Theme.FONT_BASE);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnRemove);
        buttons.add(btnClose);
        buttons.add(btnSave);
        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setOpaque(false);
        bottom.add(Theme.fieldLabel("Ghi chú đơn thuốc"), BorderLayout.NORTH);
        bottom.add(new JScrollPane(taNote), BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.heading("Đơn thuốc - " + appointment.getPatientName()), BorderLayout.NORTH);
        head.add(top, BorderLayout.CENTER);
        root.add(head, BorderLayout.NORTH);
        root.add(sp, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        if (existing != null) {
            for (PrescriptionLine l : existing.getLines()) {
                addToTable(l);
            }
            taNote.setText(Format.nz(existing.getNote()));
        }

        // Chọn thuốc thì gợi ý sẵn đơn vị và hướng dẫn mặc định của danh mục
        cbMedicine.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                Medicine m = selectedMedicine();
                if (m != null) {
                    tfUnit.setText(Format.nz(m.getUnit()));
                    tfInstruction.setText(Format.nz(m.getInstruction()));
                }
            }
        });
        tfSearch.addActionListener(e -> btnFind.doClick());
        btnAddLine.addActionListener(e -> addLine());
        btnRemove.addActionListener(e -> removeSelected());
        btnClose.addActionListener(e -> dispose());
        setContentPane(root);
        pack();
        setLocationRelativeTo(owner);
    }

    private Medicine selectedMedicine() {
        @SuppressWarnings("unchecked")
        Choice<Medicine> choice = (Choice<Medicine>) cbMedicine.getSelectedItem();
        return choice == null ? null : choice.getValue();
    }

    private void addLine() {
        Medicine m = selectedMedicine();
        if (m == null) {
            showError("Vui lòng tìm và chọn một thuốc đang hoạt động.");
            return;
        }
        for (PrescriptionLine l : lines) {
            if (l.getMedicineId() == m.getMedicineId()) {
                showError("Thuốc này đã có trong đơn. Mỗi thuốc chỉ được thêm một lần.");
                return;
            }
        }
        if (tfUnit.getText().trim().isEmpty() || tfDosage.getText().trim().isEmpty()
                || tfInstruction.getText().trim().isEmpty()) {
            showError("Vui lòng nhập đơn vị, liều dùng và hướng dẫn sử dụng.");
            return;
        }
        PrescriptionLine line = new PrescriptionLine();
        line.setMedicineId(m.getMedicineId());
        line.setMedicineName(m.getName());
        line.setQuantity(((Number) spQuantity.getValue()).intValue());
        line.setUnit(tfUnit.getText().trim());
        line.setDosage(tfDosage.getText().trim());
        line.setInstruction(tfInstruction.getText().trim());
        addToTable(line);
        spQuantity.setValue(1);
        tfDosage.setText("");
    }

    private void addToTable(PrescriptionLine line) {
        lines.add(line);
        model.addRow(new Object[]{line.getMedicineName(), line.getQuantity(), Format.nz(line.getUnit()),
                Format.nz(line.getDosage()), Format.nz(line.getInstruction())});
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= lines.size()) {
            showError("Vui lòng chọn dòng thuốc cần xóa.");
            return;
        }
        lines.remove(row);
        model.removeRow(row);
    }

    /** Nạp kết quả tra cứu vào danh sách chọn thuốc. */
    public void setMedicines(List<Medicine> medicines) {
        cbMedicine.removeAllItems();
        for (Medicine m : medicines) {
            String label = m.getName() + (m.getActiveIng() == null || m.getActiveIng().trim().isEmpty()
                    ? "" : " - " + m.getActiveIng());
            cbMedicine.addItem(new Choice<>(label, m));
        }
    }

    public String getSearchText() {
        return tfSearch.getText();
    }

    public List<PrescriptionLine> getLines() {
        return new ArrayList<>(lines);
    }

    public String getNote() {
        return taNote.getText();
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

    public RoundedButton getSaveButton() {
        return btnSave;
    }
}

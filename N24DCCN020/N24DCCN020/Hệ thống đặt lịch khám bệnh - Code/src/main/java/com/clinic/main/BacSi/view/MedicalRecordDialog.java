package com.clinic.main.BacSi.view;

import com.clinic.DungChung.model.MedicalRecord;
import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.FormPanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BacSi.model.DoctorAppointment;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;

/**
 * Hộp thoại ghi phiếu khám: triệu chứng, sinh hiệu, chẩn đoán (bắt buộc), nhận xét lâm sàng, hướng điều trị, xét nghiệm.
 */
public class MedicalRecordDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JTextArea taSymptoms = area();
    private final JTextArea taVitals = area();
    private final JTextArea taDiagnosis = area();
    private final JTextArea taNote = area();
    private final JTextArea taTreatment = area();
    private final JTextArea taLabs = area();
    private final RoundedButton btnSave = Theme.primaryButton("Lưu phiếu khám");
    private final RoundedButton btnClose = Theme.secondaryButton("Đóng");

    private final int appointmentId;

    /** @param existing phiếu khám đã lưu để chỉnh sửa; null nếu chưa có */
    public MedicalRecordDialog(Window owner, DoctorAppointment appointment, MedicalRecord existing) {
        super(owner, "Phiếu khám", ModalityType.APPLICATION_MODAL);
        this.appointmentId = appointment.getAppointmentId();
        if (existing != null) {
            taSymptoms.setText(Format.nz(existing.getSymptoms()));
            taVitals.setText(Format.nz(existing.getVitalSigns()));
            taDiagnosis.setText(Format.nz(existing.getDiagnosis()));
            taNote.setText(Format.nz(existing.getClinicalNote()));
            taTreatment.setText(Format.nz(existing.getTreatmentPlan()));
            taLabs.setText(Format.nz(existing.getLabResults()));
        }

        FormPanel form = new FormPanel();
        form.addRow("Triệu chứng *", scroll(taSymptoms));
        form.addRow("Sinh hiệu *", scroll(taVitals));
        form.addRow("Chẩn đoán *", scroll(taDiagnosis));
        form.addRow("Nhận xét lâm sàng", scroll(taNote));
        form.addRow("Hướng điều trị", scroll(taTreatment));
        form.addRow("Kết quả xét nghiệm", scroll(taLabs));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnClose);
        buttons.add(btnSave);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.heading("Phiếu khám - " + appointment.getPatientName()), BorderLayout.NORTH);
        head.add(Theme.mutedLabel("Các mục có dấu * là bắt buộc trước khi hoàn thành lượt khám."), BorderLayout.SOUTH);
        root.add(head, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        btnClose.addActionListener(e -> dispose());
        setContentPane(root);
        pack();
        setLocationRelativeTo(owner);
    }

    private static JTextArea area() {
        JTextArea a = new JTextArea(3, 40);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(Theme.FONT_BASE);
        return a;
    }

    private static JScrollPane scroll(JTextArea area) {
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(420, 70));
        return sp;
    }

    /** Dữ liệu đang nhập trên form (chưa kiểm tra). */
    public MedicalRecord getRecord() {
        MedicalRecord m = new MedicalRecord();
        m.setAppointmentId(appointmentId);
        m.setSymptoms(taSymptoms.getText());
        m.setVitalSigns(taVitals.getText());
        m.setDiagnosis(taDiagnosis.getText());
        m.setClinicalNote(taNote.getText());
        m.setTreatmentPlan(taTreatment.getText());
        m.setLabResults(taLabs.getText());
        return m;
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.WARNING_MESSAGE);
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public RoundedButton getSaveButton() {
        return btnSave;
    }
}

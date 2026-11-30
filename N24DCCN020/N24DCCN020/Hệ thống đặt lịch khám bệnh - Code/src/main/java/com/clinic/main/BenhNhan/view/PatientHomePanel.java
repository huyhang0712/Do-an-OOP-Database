package com.clinic.main.BenhNhan.view;

import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.ReloadablePanel;
import com.clinic.DungChung.view.component.TableFactory;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BenhNhan.model.AppointmentInfo;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.List;

/**
 * Trang chủ bệnh nhân: lời chào và các lịch hẹn "Đã xác nhận" sắp tới.
 */
public class PatientHomePanel extends ReloadablePanel {

    private static final long serialVersionUID = 1L;

    private final JLabel lbGreeting = new JLabel(" ");
    private final JLabel lbSummary = new JLabel(" ");
    private final DefaultTableModel model =
            TableFactory.readOnlyModel("Bác sĩ", "Chuyên khoa", "Ngày", "Giờ", "Trạng thái");

    public PatientHomePanel() {
        super("Trang chủ");
        getBody().setLayout(new BorderLayout(0, 12));

        JPanel head = new JPanel(new BorderLayout(0, 4));
        head.setOpaque(false);
        lbGreeting.setFont(Theme.FONT_HEADING);
        lbSummary.setFont(Theme.FONT_BASE);
        lbSummary.setForeground(Theme.TEXT_MUTED);
        head.add(lbGreeting, BorderLayout.NORTH);
        head.add(lbSummary, BorderLayout.SOUTH);
        getBody().add(head, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(TableFactory.create(model));
        sp.setBorder(BorderFactory.createTitledBorder("Lịch hẹn sắp tới"));
        getBody().add(sp, BorderLayout.CENTER);
    }

    public void setGreeting(String fullName) {
        lbGreeting.setText("Xin chào, " + Format.nz(fullName) + "!");
    }

    /** Hiển thị thông điệp (ví dụ khi tài khoản chưa có hồ sơ) thay cho hộp thoại lỗi. */
    public void setMessage(String message) {
        lbSummary.setText(message);
    }

    public void setUpcoming(List<AppointmentInfo> upcoming, int total) {
        model.setRowCount(0);
        for (AppointmentInfo a : upcoming) {
            model.addRow(new Object[]{a.getDoctorName(), a.getSpecialtyName(), Format.date(a.getWorkDate()),
                    Format.time(a.getStartTime()) + " - " + Format.time(a.getEndTime()), a.getStatus().getDbValue()});
        }
        lbSummary.setText(total == 0
                ? "Bạn chưa có lịch hẹn sắp tới. Chọn \"Đặt lịch khám\" để đặt lịch mới."
                : "Bạn có " + total + " lịch hẹn sắp tới.");
    }
}

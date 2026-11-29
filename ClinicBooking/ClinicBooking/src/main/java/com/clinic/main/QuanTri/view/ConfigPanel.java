package com.clinic.main.QuanTri.view;

import com.clinic.DungChung.service.ConfigKeys;
import com.clinic.DungChung.view.component.FormPanel;
import com.clinic.DungChung.view.component.ReloadablePanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;

/** Cấu hình hệ thống: giờ làm việc, thời lượng ca, số bệnh nhân tối đa, quy định hủy/dời, bảo mật và thông tin phòng khám. */
public class ConfigPanel extends ReloadablePanel {
    private static final long serialVersionUID = 1L;

    private final Map<String, JTextField> fields = new LinkedHashMap<>();
    private final RoundedButton btnSave = Theme.primaryButton("Lưu cấu hình");
    private final RoundedButton btnReload = Theme.secondaryButton("Hoàn tác thay đổi");

    public ConfigPanel() {
        super("Cấu hình hệ thống");
        FormPanel form = new FormPanel();
        form.addFull(Theme.heading("Giờ làm việc và ca khám"));
        add(form, ConfigKeys.WORK_OPEN_TIME, "Giờ mở cửa (HH:mm)");
        add(form, ConfigKeys.WORK_CLOSE_TIME, "Giờ đóng cửa (HH:mm)");
        add(form, ConfigKeys.MIN_SLOT_MINUTES, "Thời lượng ca khám tối thiểu (phút)");
        add(form, ConfigKeys.MAX_PATIENTS_PER_SLOT, "Số bệnh nhân tối đa mỗi ca");
        add(form, ConfigKeys.SCHEDULE_MIN_ADVANCE_DAYS, "Bác sĩ đăng ký ca trước (ngày)");
        form.addFull(Theme.heading("Quy định hủy và dời lịch"));
        add(form, ConfigKeys.CANCEL_MIN_HOURS, "Hủy lịch trước giờ khám tối thiểu (giờ)");
        add(form, ConfigKeys.RESCHEDULE_MIN_HOURS, "Dời lịch trước giờ khám tối thiểu (giờ)");
        form.addFull(Theme.heading("Bảo mật tài khoản"));
        add(form, ConfigKeys.PASSWORD_MIN_LENGTH, "Độ dài mật khẩu tối thiểu");

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Theme.BACKGROUND);
        wrap.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        wrap.add(form, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(wrap);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.getVerticalScrollBar().setUnitIncrement(16);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        actions.setOpaque(false);
        actions.add(btnSave);
        actions.add(btnReload);
        getBody().add(sp, BorderLayout.CENTER);
        getBody().add(actions, BorderLayout.SOUTH);
    }

    private void add(FormPanel form, String key, String label) {
        JTextField tf = Theme.textField(30);
        fields.put(key, tf);
        form.addRow(label, tf);
    }

    public void setValues(Map<String, String> values) {
        for (Map.Entry<String, JTextField> e : fields.entrySet()) {
            e.getValue().setText(values.getOrDefault(e.getKey(), ""));
        }
    }

    public Map<String, String> getValues() {
        Map<String, String> m = new LinkedHashMap<>();
        for (Map.Entry<String, JTextField> e : fields.entrySet()) {
            m.put(e.getKey(), e.getValue().getText().trim());
        }
        return m;
    }

    public RoundedButton getSaveButton() { return btnSave; }
    public RoundedButton getReloadButton() { return btnReload; }
}

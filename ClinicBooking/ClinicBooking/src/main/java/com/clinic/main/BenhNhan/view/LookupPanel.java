package com.clinic.main.BenhNhan.view;

import com.clinic.DungChung.model.Service;
import com.clinic.DungChung.model.Specialty;
import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.component.Choice;
import com.clinic.DungChung.view.component.DateField;
import com.clinic.DungChung.view.component.ReloadablePanel;
import com.clinic.DungChung.view.component.RoundedButton;
import com.clinic.DungChung.view.component.TableFactory;
import com.clinic.DungChung.view.component.WrapLayout;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.main.BenhNhan.model.DoctorInfo;
import com.clinic.main.BenhNhan.model.ScheduleSlot;
import com.clinic.main.BenhNhan.service.CatalogService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình tra cứu thông tin: chuyên khoa, bác sĩ, dịch vụ khám và lịch làm việc của bác sĩ.
 */
@SuppressWarnings("unchecked")
public class LookupPanel extends ReloadablePanel {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel specialtyModel = TableFactory.readOnlyModel("Chuyên khoa", "Mô tả");
    private final DefaultTableModel doctorModel =
            TableFactory.readOnlyModel("Bác sĩ", "Chuyên khoa", "Kinh nghiệm (năm)", "Trình độ", "Phí khám");
    private final DefaultTableModel serviceModel = TableFactory.readOnlyModel("Dịch vụ", "Mô tả", "Đơn giá");
    private final DefaultTableModel scheduleModel =
            TableFactory.readOnlyModel("Ngày", "Bắt đầu", "Kết thúc", "Số chỗ tối đa", "Còn trống");

    private final JComboBox<Choice<Integer>> cbSpecialty = new JComboBox<>();
    private final JTextField tfKeyword = Theme.textField(16);
    private final RoundedButton btnSearch = Theme.primaryButton("Tìm bác sĩ");
    private final JTable doctorTable = TableFactory.create(doctorModel);
    private final JTextArea taDoctorDetail = new JTextArea(4, 40);

    private final JComboBox<DoctorInfo> cbScheduleDoctor = new JComboBox<>();
    private final DateField scheduleFrom = new DateField(LocalDate.now());
    private final RoundedButton btnLoadSchedule = Theme.primaryButton("Xem lịch");

    private List<DoctorInfo> currentDoctors = new ArrayList<>();

    public LookupPanel() {
        super("Tra cứu thông tin");
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BOLD);
        tabs.addTab("Chuyên khoa", scroll(TableFactory.create(specialtyModel)));
        tabs.addTab("Bác sĩ", buildDoctorTab());
        tabs.addTab("Dịch vụ khám", scroll(TableFactory.create(serviceModel)));
        tabs.addTab("Lịch làm việc", buildScheduleTab());
        getBody().setLayout(new BorderLayout());
        getBody().add(tabs, BorderLayout.CENTER);

        doctorTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDoctorDetail();
            }
        });
    }

    private JPanel buildDoctorTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JPanel filter = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        filter.setOpaque(false);
        filter.add(Theme.fieldLabel("Chuyên khoa"));
        cbSpecialty.setPreferredSize(new Dimension(220, 36));
        filter.add(cbSpecialty);
        filter.add(Theme.fieldLabel("Tên bác sĩ"));
        filter.add(tfKeyword);
        filter.add(btnSearch);
        panel.add(filter, BorderLayout.NORTH);
        panel.add(scroll(doctorTable), BorderLayout.CENTER);
        taDoctorDetail.setEditable(false);
        taDoctorDetail.setLineWrap(true);
        taDoctorDetail.setWrapStyleWord(true);
        taDoctorDetail.setFont(Theme.FONT_BASE);
        JScrollPane detail = new JScrollPane(taDoctorDetail);
        detail.setBorder(BorderFactory.createTitledBorder("Giới thiệu bác sĩ"));
        panel.add(detail, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildScheduleTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JPanel filter = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        filter.setOpaque(false);
        filter.add(Theme.fieldLabel("Bác sĩ"));
        cbScheduleDoctor.setPreferredSize(new Dimension(260, 36));
        filter.add(cbScheduleDoctor);
        filter.add(Theme.fieldLabel("Từ ngày"));
        scheduleFrom.setPreferredSize(new Dimension(130, 36));
        filter.add(scheduleFrom);
        filter.add(btnLoadSchedule);
        filter.add(Box.createHorizontalStrut(4));
        filter.add(Theme.mutedLabel("(hiển thị " + com.clinic.main.BenhNhan.service.CatalogService.SCHEDULE_DAYS + " ngày)"));
        panel.add(filter, BorderLayout.NORTH);
        panel.add(scroll(TableFactory.create(scheduleModel)), BorderLayout.CENTER);
        return panel;
    }

    private JScrollPane scroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        return sp;
    }

    // ------------------------------------------------------------------ API cho controller

    public void setSpecialties(List<Specialty> specialties) {
        specialtyModel.setRowCount(0);
        Object selected = cbSpecialty.getSelectedItem();
        Integer selectedId = selected instanceof Choice ? ((Choice<Integer>) selected).getValue() : null;
        cbSpecialty.removeAllItems();
        cbSpecialty.addItem(new Choice<Integer>("Tất cả chuyên khoa", null));
        for (Specialty s : specialties) {
            specialtyModel.addRow(new Object[]{s.getName(), Format.nz(s.getDescription())});
            Choice<Integer> c = new Choice<>(s.getName(), s.getSpecialtyId());
            cbSpecialty.addItem(c);
            if (selectedId != null && selectedId == s.getSpecialtyId()) {
                cbSpecialty.setSelectedItem(c);
            }
        }
    }

    public void setDoctors(List<DoctorInfo> doctors) {
        currentDoctors = doctors;
        doctorModel.setRowCount(0);
        taDoctorDetail.setText("");
        for (DoctorInfo d : doctors) {
            doctorModel.addRow(new Object[]{d.getDoctor().getFullName(), d.getSpecialtyName(),
                    d.getDoctor().getExperience() == null ? "" : d.getDoctor().getExperience(),
                    Format.nz(d.getDoctor().getQualification()), Format.money(d.getConsultationFee())});
        }
    }

    /** Danh sách bác sĩ cho tab Lịch làm việc (giữ lại bác sĩ đang chọn nếu còn). */
    public void setScheduleDoctors(List<DoctorInfo> doctors) {
        DoctorInfo old = (DoctorInfo) cbScheduleDoctor.getSelectedItem();
        cbScheduleDoctor.removeAllItems();
        for (DoctorInfo d : doctors) {
            cbScheduleDoctor.addItem(d);
            if (old != null && old.getDoctor().getDoctorId() == d.getDoctor().getDoctorId()) {
                cbScheduleDoctor.setSelectedItem(d);
            }
        }
    }

    public void setServices(List<Service> services) {
        serviceModel.setRowCount(0);
        for (Service s : services) {
            serviceModel.addRow(new Object[]{s.getName(), Format.nz(s.getDescription()), Format.money(s.getPrice())});
        }
    }

    public void setSchedule(List<ScheduleSlot> slots) {
        scheduleModel.setRowCount(0);
        for (ScheduleSlot s : slots) {
            scheduleModel.addRow(new Object[]{Format.date(s.getSchedule().getWorkDate()),
                    Format.time(s.getSchedule().getStartTime()), Format.time(s.getSchedule().getEndTime()),
                    s.getSchedule().getMaxPatients(), s.getRemaining()});
        }
    }

    private void showDoctorDetail() {
        int row = doctorTable.getSelectedRow();
        if (row < 0 || row >= currentDoctors.size()) {
            taDoctorDetail.setText("");
            return;
        }
        DoctorInfo d = currentDoctors.get(row);
        String bio = d.getDoctor().getBio();
        taDoctorDetail.setText(bio == null || bio.trim().isEmpty() ? "Chưa có thông tin giới thiệu." : bio);
        taDoctorDetail.setCaretPosition(0);
    }

    public Integer getSelectedSpecialtyId() {
        Object o = cbSpecialty.getSelectedItem();
        return o instanceof Choice ? ((Choice<Integer>) o).getValue() : null;
    }

    public String getKeyword() {
        return tfKeyword.getText();
    }

    public DoctorInfo getSelectedScheduleDoctor() {
        return (DoctorInfo) cbScheduleDoctor.getSelectedItem();
    }

    public LocalDate getScheduleFrom() {
        return scheduleFrom.getDate();
    }

    public RoundedButton getSearchButton() {
        return btnSearch;
    }

    public RoundedButton getLoadScheduleButton() {
        return btnLoadSchedule;
    }
}

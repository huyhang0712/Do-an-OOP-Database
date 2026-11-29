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

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình đặt lịch khám: chọn chuyên khoa, bác sĩ (hoặc để hệ thống gợi ý), ngày khám,
 * chọn ca còn chỗ, nhập lý do khám, chọn dịch vụ và xem chi phí dự kiến trước khi xác nhận.
 */
@SuppressWarnings("unchecked")
public class BookingPanel extends ReloadablePanel {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Choice<Integer>> cbSpecialty = new JComboBox<>();
    private final JComboBox<Choice<Integer>> cbDoctor = new JComboBox<>();
    private final DateField dateField = new DateField(LocalDate.now());
    private final RoundedButton btnFind = Theme.primaryButton("Tìm ca khám");

    private final DefaultTableModel slotModel =
            TableFactory.readOnlyModel("Bác sĩ", "Ngày", "Bắt đầu", "Kết thúc", "Còn trống");
    private final JTable slotTable = TableFactory.create(slotModel);

    private final JTextArea taReason = new JTextArea(4, 30);
    private final JList<Service> serviceList = new JList<>();
    private final JLabel lbEstimate = new JLabel("Chưa chọn ca khám");
    private final RoundedButton btnBook = Theme.primaryButton("Đặt lịch");

    private List<ScheduleSlot> slots = new ArrayList<>();
    private boolean updating;

    public BookingPanel() {
        super("Đặt lịch khám");
        TableFactory.setColumnWidths(slotTable, 140, 90, 70, 70, 70);
        getBody().setLayout(new BorderLayout(0, 10));
        getBody().add(buildSearchBar(), BorderLayout.NORTH);

        JScrollPane slotScroll = new JScrollPane(slotTable);
        slotScroll.setBorder(BorderFactory.createTitledBorder("Ca khám còn chỗ"));
        JPanel form = buildForm();
        form.setPreferredSize(new Dimension(320, 0));
        getBody().add(slotScroll, BorderLayout.CENTER);
        getBody().add(form, BorderLayout.EAST);
    }

    private JPanel buildSearchBar() {
        JPanel bar = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        bar.setOpaque(false);
        cbSpecialty.setPreferredSize(new Dimension(200, 36));
        cbDoctor.setPreferredSize(new Dimension(220, 36));
        dateField.setPreferredSize(new Dimension(130, 36));
        bar.add(Theme.fieldLabel("Chuyên khoa"));
        bar.add(cbSpecialty);
        bar.add(Theme.fieldLabel("Bác sĩ"));
        bar.add(cbDoctor);
        bar.add(Theme.fieldLabel("Ngày khám"));
        bar.add(dateField);
        bar.add(btnFind);
        return bar;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new BorderLayout(0, 8));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setOpaque(false);
        top.add(Theme.fieldLabel("Lý do khám (bắt buộc)"), BorderLayout.NORTH);
        taReason.setLineWrap(true);
        taReason.setWrapStyleWord(true);
        taReason.setFont(Theme.FONT_BASE);
        top.add(new JScrollPane(taReason), BorderLayout.CENTER);
        form.add(top, BorderLayout.NORTH);

        JPanel middle = new JPanel(new BorderLayout(0, 4));
        middle.setOpaque(false);
        middle.add(Theme.fieldLabel("Dịch vụ khám (nếu có)"), BorderLayout.NORTH);
        serviceList.setCellRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                Service s = (Service) value;
                return super.getListCellRendererComponent(list,
                        s.getName() + " - " + Format.money(s.getPrice()), index, selected, focus);
            }
        });
        serviceList.setToolTipText("Giữ Ctrl để chọn nhiều dịch vụ");
        middle.add(new JScrollPane(serviceList), BorderLayout.CENTER);
        form.add(middle, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        lbEstimate.setFont(Theme.FONT_HEADING);
        lbEstimate.setForeground(Theme.PRIMARY);
        bottom.add(lbEstimate, BorderLayout.NORTH);
        bottom.add(btnBook, BorderLayout.SOUTH);
        form.add(bottom, BorderLayout.SOUTH);
        return form;
    }

    // ------------------------------------------------------------------ API cho controller

    public void setSpecialties(List<Specialty> specialties) {
        updating = true;
        Integer old = getSelectedSpecialtyId();
        cbSpecialty.removeAllItems();
        Choice<Integer> toSelect = null;
        for (Specialty s : specialties) {
            Choice<Integer> c = new Choice<>(s.getName(), s.getSpecialtyId());
            cbSpecialty.addItem(c);
            if (old != null && old == s.getSpecialtyId()) {
                toSelect = c;
            }
        }
        if (toSelect != null) {
            cbSpecialty.setSelectedItem(toSelect);
        }
        updating = false;
    }

    /** Nạp bác sĩ của chuyên khoa; mục đầu tiên là "Hệ thống gợi ý" (giá trị null). */
    public void setDoctors(List<DoctorInfo> doctors) {
        updating = true;
        cbDoctor.removeAllItems();
        cbDoctor.addItem(new Choice<Integer>("Hệ thống gợi ý", null));
        for (DoctorInfo d : doctors) {
            cbDoctor.addItem(new Choice<>(d.getDoctor().getFullName(), d.getDoctor().getDoctorId()));
        }
        updating = false;
    }

    public void setServices(List<Service> services) {
        serviceList.setListData(services.toArray(new Service[0]));
    }

    public void setSlots(List<ScheduleSlot> newSlots) {
        slots = newSlots;
        slotModel.setRowCount(0);
        for (ScheduleSlot s : newSlots) {
            slotModel.addRow(new Object[]{s.getDoctorName(), Format.date(s.getSchedule().getWorkDate()),
                    Format.time(s.getSchedule().getStartTime()), Format.time(s.getSchedule().getEndTime()),
                    s.getRemaining()});
        }
        setEstimate(null);
    }

    public void setEstimate(String text) {
        lbEstimate.setText(text == null ? "Chưa chọn ca khám" : "Chi phí dự kiến: " + text);
    }

    public void resetForm() {
        taReason.setText("");
        serviceList.clearSelection();
    }

    public ScheduleSlot getSelectedSlot() {
        int row = slotTable.getSelectedRow();
        return row < 0 || row >= slots.size() ? null : slots.get(row);
    }

    public List<Service> getSelectedServices() {
        return new ArrayList<>(serviceList.getSelectedValuesList());
    }

    public String getReason() {
        return taReason.getText();
    }

    public Integer getSelectedSpecialtyId() {
        Object o = cbSpecialty.getSelectedItem();
        return o instanceof Choice ? ((Choice<Integer>) o).getValue() : null;
    }

    public Integer getSelectedDoctorId() {
        Object o = cbDoctor.getSelectedItem();
        return o instanceof Choice ? ((Choice<Integer>) o).getValue() : null;
    }

    public LocalDate getDate() {
        return dateField.getDate();
    }

    public void addSpecialtyListener(Runnable r) {
        cbSpecialty.addActionListener(e -> {
            if (!updating) {
                r.run();
            }
        });
    }

    public void addSlotOrServiceListener(Runnable r) {
        slotTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                r.run();
            }
        });
        serviceList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                r.run();
            }
        });
    }

    public RoundedButton getFindButton() {
        return btnFind;
    }

    public RoundedButton getBookButton() {
        return btnBook;
    }
}

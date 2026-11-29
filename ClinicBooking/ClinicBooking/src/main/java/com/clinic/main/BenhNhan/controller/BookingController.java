package com.clinic.main.BenhNhan.controller;

import com.clinic.DungChung.model.Appointment;
import com.clinic.DungChung.model.Service;
import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.util.Async;
import com.clinic.DungChung.util.Format;
import com.clinic.main.BenhNhan.model.ScheduleSlot;
import com.clinic.main.BenhNhan.service.BookingService;
import com.clinic.main.BenhNhan.service.CatalogService;
import com.clinic.main.BenhNhan.view.BookingPanel;

import java.util.ArrayList;
import java.util.List;

/**
 * Điều khiển màn hình đặt lịch khám: tìm ca trống, tính chi phí dự kiến, xác nhận đặt lịch.
 */
public class BookingController {

    private final BookingPanel view;
    private final CatalogService catalogService;
    private final BookingService bookingService;

    public BookingController(BookingPanel view, CatalogService catalogService, BookingService bookingService) {
        this.view = view;
        this.catalogService = catalogService;
        this.bookingService = bookingService;
        view.setOnShowListener(this::reload);
        view.addSpecialtyListener(this::loadDoctors);
        view.addSlotOrServiceListener(this::updateEstimate);
        view.getFindButton().addActionListener(e -> findSlots());
        view.getBookButton().addActionListener(e -> book());
    }

    private void reload() {
        Async.run(catalogService::listServices, view::setServices, view::showError);
        Async.run(catalogService::listSpecialties, specialties -> {
            view.setSpecialties(specialties);
            loadDoctors();
        }, view::showError);
    }

    private void loadDoctors() {
        final Integer specialtyId = view.getSelectedSpecialtyId();
        if (specialtyId == null) {
            view.setDoctors(new ArrayList<>());
            return;
        }
        Async.run(() -> catalogService.listDoctors(specialtyId, null), view::setDoctors, view::showError);
    }

    private void findSlots() {
        final Integer specialtyId = view.getSelectedSpecialtyId();
        final Integer doctorId = view.getSelectedDoctorId();
        Async.run(() -> bookingService.findAvailableSlots(specialtyId, doctorId, view.getDate()), slots -> {
            view.setSlots(slots);
            if (slots.isEmpty()) {
                view.showInfo("Đã hết chỗ trong ngày này. Vui lòng chọn lại ngày hoặc bác sĩ khác.");
            }
        }, view::showError);
    }

    private void updateEstimate() {
        ScheduleSlot slot = view.getSelectedSlot();
        if (slot == null) {
            view.setEstimate(null);
            return;
        }
        view.setEstimate(Format.money(bookingService.estimateCost(slot, view.getSelectedServices())));
    }

    private void book() {
        final ScheduleSlot slot = view.getSelectedSlot();
        if (slot == null) {
            view.showError("Vui lòng chọn một ca khám.");
            return;
        }
        final String reason = view.getReason();
        if (reason == null || reason.trim().isEmpty()) {
            view.showError("Vui lòng nhập lý do khám.");
            return;
        }
        final List<Service> services = view.getSelectedServices();
        final List<Integer> serviceIds = new ArrayList<>();
        StringBuilder names = new StringBuilder();
        for (Service s : services) {
            serviceIds.add(s.getServiceId());
            names.append(names.length() == 0 ? "" : ", ").append(s.getName());
        }
        String summary = "Bác sĩ: " + slot.getDoctorName() + " (" + slot.getSpecialtyName() + ")\n"
                + "Thời gian: " + Format.dateTime(slot.getStart()) + "\n"
                + "Dịch vụ: " + (names.length() == 0 ? "không" : names) + "\n"
                + "Chi phí dự kiến: " + Format.money(bookingService.estimateCost(slot, services)) + "\n\n"
                + "Xác nhận đặt lịch khám?";
        if (!view.confirm(summary, "Xác nhận đặt lịch")) {
            return; // quay lại chỉnh sửa thông tin
        }
        final int userId = SessionManager.getInstance().getCurrentUser().getUserId();
        view.getBookButton().setEnabled(false);
        Async.run(() -> bookingService.book(userId, slot.getSchedule().getScheduleId(), reason, serviceIds),
                (Appointment a) -> {
                    view.getBookButton().setEnabled(true);
                    view.showInfo("Đặt lịch thành công! Mã lịch hẹn: " + a.getAppointmentId()
                            + "\nTrạng thái: " + a.getStatus().getDbValue());
                    view.resetForm();
                    findSlots();
                },
                message -> {
                    view.getBookButton().setEnabled(true);
                    view.showError(message);
                    findSlots(); // làm mới danh sách vì ca có thể vừa hết chỗ
                });
    }
}

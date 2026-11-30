package com.clinic.main.BenhNhan.controller;

import com.clinic.DungChung.util.Async;
import com.clinic.main.BenhNhan.model.DoctorInfo;
import com.clinic.main.BenhNhan.service.CatalogService;
import com.clinic.main.BenhNhan.view.LookupPanel;

/**
 * Điều khiển màn hình tra cứu: nạp danh mục khi mở màn hình, lọc bác sĩ và xem lịch làm việc.
 */
public class LookupController {

    private final LookupPanel view;
    private final CatalogService service;

    public LookupController(LookupPanel view, CatalogService service) {
        this.view = view;
        this.service = service;
        view.setOnShowListener(this::reload);
        view.getSearchButton().addActionListener(e -> searchDoctors());
        view.getLoadScheduleButton().addActionListener(e -> loadSchedule());
    }

    private void reload() {
        Async.run(service::listSpecialties, view::setSpecialties, view::showError);
        Async.run(service::listServices, view::setServices, view::showError);
        Async.run(() -> service.listDoctors(null, null), doctors -> {
            view.setScheduleDoctors(doctors);
            searchDoctors();
        }, view::showError);
    }

    private void searchDoctors() {
        final Integer specialtyId = view.getSelectedSpecialtyId();
        final String keyword = view.getKeyword();
        Async.run(() -> service.listDoctors(specialtyId, keyword), view::setDoctors, view::showError);
    }

    private void loadSchedule() {
        final DoctorInfo doctor = view.getSelectedScheduleDoctor();
        if (doctor == null) {
            view.showError("Vui lòng chọn bác sĩ.");
            return;
        }
        Async.run(() -> service.listDoctorSchedule(doctor.getDoctor().getDoctorId(), view.getScheduleFrom()),
                slots -> {
                    view.setSchedule(slots);
                    if (slots.isEmpty()) {
                        view.showInfo("Bác sĩ chưa có lịch làm việc trong khoảng thời gian này.");
                    }
                }, view::showError);
    }
}

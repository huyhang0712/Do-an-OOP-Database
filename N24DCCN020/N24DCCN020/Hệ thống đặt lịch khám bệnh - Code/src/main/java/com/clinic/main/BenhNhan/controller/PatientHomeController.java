package com.clinic.main.BenhNhan.controller;

import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.DungChung.model.User;
import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.util.Async;
import com.clinic.main.BenhNhan.model.AppointmentInfo;
import com.clinic.main.BenhNhan.service.AppointmentManagementService;
import com.clinic.main.BenhNhan.view.PatientHomePanel;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Điều khiển trang chủ bệnh nhân: hiển thị lịch hẹn "Đã xác nhận" sắp tới (gần nhất trước).
 */
public class PatientHomeController {

    private static final int MAX_ROWS = 5;

    private final PatientHomePanel view;
    private final AppointmentManagementService service;

    public PatientHomeController(PatientHomePanel view, AppointmentManagementService service) {
        this.view = view;
        this.service = service;
        view.setOnShowListener(this::reload);
    }

    private void reload() {
        final User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }
        view.setGreeting(user.getFullName());
        Async.run(() -> service.listMyAppointments(user.getUserId()), all -> {
            LocalDateTime now = LocalDateTime.now();
            List<AppointmentInfo> upcoming = new ArrayList<>();
            for (AppointmentInfo a : all) {
                if (a.getStatus() == AppointmentStatus.CONFIRMED && a.getStart().isAfter(now)) {
                    upcoming.add(a);
                }
            }
            upcoming.sort(Comparator.comparing(AppointmentInfo::getStart));
            view.setUpcoming(upcoming.size() > MAX_ROWS ? upcoming.subList(0, MAX_ROWS) : upcoming, upcoming.size());
        }, view::setMessage);
    }
}

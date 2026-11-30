package com.clinic.main.BacSi.controller;

import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.util.Async;
import com.clinic.main.BacSi.model.ScheduleSummary;
import com.clinic.main.BacSi.service.ScheduleService;
import com.clinic.main.BacSi.view.DoctorSchedulePanel;
import com.clinic.main.BacSi.view.ScheduleDialog;

import javax.swing.SwingUtilities;

/**
 * Điều khiển màn hình lịch làm việc của bác sĩ: nạp danh sách ca, thêm, sửa, xóa ca.
 */
public class DoctorScheduleController {

    private final DoctorSchedulePanel view;
    private final ScheduleService service;

    public DoctorScheduleController(DoctorSchedulePanel view, ScheduleService service) {
        this.view = view;
        this.service = service;
        view.setOnShowListener(this::reload);
        view.getSearchButton().addActionListener(e -> reload());
        view.getAddButton().addActionListener(e -> openDialog(null));
        view.getEditButton().addActionListener(e -> edit());
        view.getDeleteButton().addActionListener(e -> delete());
    }

    private int userId() {
        return SessionManager.getInstance().getCurrentUser().getUserId();
    }

    private void reload() {
        final int userId = userId();
        Async.run(() -> service.listSchedules(userId, view.getFrom(), view.getTo()),
                view::setSchedules, view::showError);
    }

    private void edit() {
        ScheduleSummary selected = view.getSelected();
        if (selected == null) {
            view.showError("Vui lòng chọn một ca làm việc.");
            return;
        }
        openDialog(selected);
    }

    /** Mở hộp thoại thêm (existing = null) hoặc sửa ca. */
    private void openDialog(final ScheduleSummary existing) {
        final int userId = userId();
        final ScheduleDialog dialog = new ScheduleDialog(SwingUtilities.getWindowAncestor(view), existing);
        dialog.getSaveButton().addActionListener(e -> Async.run(() -> {
            if (existing == null) {
                service.create(userId, dialog.getDate(), dialog.getStartTime(), dialog.getEndTime(),
                        dialog.getMaxPatients());
            } else {
                service.update(userId, existing.getSchedule().getScheduleId(), dialog.getDate(),
                        dialog.getStartTime(), dialog.getEndTime(), dialog.getMaxPatients());
            }
            return Boolean.TRUE;
        }, ok -> {
            dialog.dispose();
            view.showInfo(existing == null ? "Đã thêm ca làm việc." : "Đã cập nhật ca làm việc.");
            reload();
        }, dialog::showError));
        dialog.setVisible(true);
    }

    private void delete() {
        final ScheduleSummary selected = view.getSelected();
        if (selected == null) {
            view.showError("Vui lòng chọn một ca làm việc.");
            return;
        }
        if (!view.confirm("Xóa ca làm việc đã chọn?", "Xóa ca")) {
            return;
        }
        final int userId = userId();
        Async.run(() -> {
            service.delete(userId, selected.getSchedule().getScheduleId());
            return Boolean.TRUE;
        }, ok -> {
            view.showInfo("Đã xóa ca làm việc.");
            reload();
        }, message -> {
            view.showError(message);
            reload();
        });
    }
}

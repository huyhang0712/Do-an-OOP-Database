package com.clinic.main.BenhNhan.controller;

import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.util.Async;
import com.clinic.main.BenhNhan.model.AppointmentInfo;
import com.clinic.main.BenhNhan.model.ScheduleSlot;
import com.clinic.main.BenhNhan.service.AppointmentManagementService;
import com.clinic.main.BenhNhan.view.MyAppointmentsPanel;
import com.clinic.main.BenhNhan.view.RescheduleDialog;

import javax.swing.SwingUtilities;

/**
 * Điều khiển màn hình quản lý lịch hẹn: nạp danh sách, hủy lịch, dời lịch.
 */
public class MyAppointmentsController {

    private final MyAppointmentsPanel view;
    private final AppointmentManagementService service;

    public MyAppointmentsController(MyAppointmentsPanel view, AppointmentManagementService service) {
        this.view = view;
        this.service = service;
        view.setOnShowListener(this::reload);
        view.getRefreshButton().addActionListener(e -> reload());
        view.getDetailButton().addActionListener(e -> showDetail());
        view.getCancelButton().addActionListener(e -> cancel());
        view.getRescheduleButton().addActionListener(e -> reschedule());
    }

    private int userId() {
        return SessionManager.getInstance().getCurrentUser().getUserId();
    }

    private void reload() {
        final int userId = userId();
        Async.run(() -> service.listMyAppointments(userId), view::setAppointments, view::showError);
    }

    private void showDetail() {
        final AppointmentInfo a = view.getSelected();
        if (a == null) {
            view.showError("Vui lòng chọn một lịch hẹn.");
            return;
        }
        final int userId = userId();
        Async.run(() -> service.listServices(userId, a.getAppointmentId()),
                services -> view.showDetail(a, services), view::showError);
    }

    /** Lấy lịch đang chọn và kiểm tra trạng thái; trả null (kèm thông báo) nếu không hợp lệ. */
    private AppointmentInfo selectedConfirmed() {
        AppointmentInfo a = view.getSelected();
        if (a == null) {
            view.showError("Vui lòng chọn một lịch hẹn.");
            return null;
        }
        if (a.getStatus() != AppointmentStatus.CONFIRMED) {
            view.showError("Chỉ thao tác được với lịch hẹn ở trạng thái \"Đã xác nhận\".");
            return null;
        }
        return a;
    }

    private void cancel() {
        final AppointmentInfo a = selectedConfirmed();
        if (a == null) {
            return;
        }
        final String reason = view.askReason("Hủy lịch hẹn", "Lý do hủy lịch (bắt buộc)");
        if (reason == null) {
            return;
        }
        final int userId = userId();
        Async.run(() -> {
            service.cancel(userId, a.getAppointmentId(), reason);
            return Boolean.TRUE;
        }, ok -> {
            view.showInfo("Đã hủy lịch hẹn thành công.");
            reload();
        }, message -> {
            view.showError(message);
            reload();
        });
    }

    private void reschedule() {
        final AppointmentInfo a = selectedConfirmed();
        if (a == null) {
            return;
        }
        final int userId = userId();
        final RescheduleDialog dialog = new RescheduleDialog(SwingUtilities.getWindowAncestor(view), a);

        dialog.getFindButton().addActionListener(e ->
                Async.run(() -> service.findSlotsForReschedule(userId, a.getAppointmentId(), dialog.getDate()),
                        slots -> {
                            dialog.setSlots(slots);
                            if (slots.isEmpty()) {
                                dialog.showInfo("Không còn ca trống trong ngày này. Vui lòng chọn ngày khác.");
                            }
                        }, dialog::showError));

        dialog.getConfirmButton().addActionListener(e -> {
            final ScheduleSlot slot = dialog.getSelectedSlot();
            if (slot == null) {
                dialog.showError("Vui lòng chọn ca khám mới.");
                return;
            }
            final String reason = dialog.getReason();
            Async.run(() -> {
                service.reschedule(userId, a.getAppointmentId(), slot.getSchedule().getScheduleId(), reason);
                return Boolean.TRUE;
            }, ok -> {
                dialog.showInfo("Dời lịch thành công.");
                dialog.dispose();
                reload();
            }, dialog::showError);
        });
        dialog.setVisible(true);
    }
}

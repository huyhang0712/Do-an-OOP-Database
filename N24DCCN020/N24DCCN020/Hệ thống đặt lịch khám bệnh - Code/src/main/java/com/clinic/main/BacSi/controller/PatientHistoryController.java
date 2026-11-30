package com.clinic.main.BacSi.controller;

import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.util.Async;
import com.clinic.DungChung.view.component.ReloadablePanel;
import com.clinic.main.BacSi.model.PatientSummary;
import com.clinic.main.BacSi.service.PatientRecordService;
import com.clinic.main.BacSi.view.PatientDetailDialog;
import com.clinic.main.BacSi.view.PatientHistoryPanel;

import javax.swing.SwingUtilities;

/**
 * Điều khiển màn hình lịch sử khám của bác sĩ: nạp danh sách bệnh nhân và mở hồ sơ, tiền sử khám.
 */
public class PatientHistoryController {

    private final PatientHistoryPanel view;
    private final PatientRecordService service;

    public PatientHistoryController(PatientHistoryPanel view, PatientRecordService service) {
        this.view = view;
        this.service = service;
        view.setOnShowListener(this::reload);
        view.getRefreshButton().addActionListener(e -> reload());
        view.getDetailButton().addActionListener(e -> showDetail());
    }

    private static int userId() {
        return SessionManager.getInstance().getCurrentUser().getUserId();
    }

    private void reload() {
        final int userId = userId();
        Async.run(() -> service.listPatients(userId), view::setPatients, view::showError);
    }

    private void showDetail() {
        PatientSummary p = view.getSelected();
        if (p == null) {
            view.showError("Vui lòng chọn một bệnh nhân.");
            return;
        }
        openDetail(view, service, userId(), p.getPatientId());
    }

    /** Nạp và mở hộp thoại hồ sơ bệnh nhân; dùng chung cho màn hình lịch sử khám và danh sách bệnh nhân cần khám. */
    static void openDetail(ReloadablePanel owner, PatientRecordService service, int userId, int patientId) {
        Async.run(() -> service.getDetail(userId, patientId),
                detail -> new PatientDetailDialog(SwingUtilities.getWindowAncestor(owner), detail).setVisible(true),
                owner::showError);
    }
}

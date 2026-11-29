package com.clinic.main.BenhNhan.controller;

import com.clinic.DungChung.model.Patient;
import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.util.Async;
import com.clinic.main.BenhNhan.model.MedicalHistoryItem;
import com.clinic.main.BenhNhan.service.AccountService;
import com.clinic.main.BenhNhan.service.HistoryService;
import com.clinic.main.BenhNhan.view.MedicalHistoryPanel;


/**
 * Điều khiển màn hình lịch sử khám: nạp danh sách và in đơn thuốc.
 */
public class MedicalHistoryController {

    private final MedicalHistoryPanel view;
    private final HistoryService historyService;
    private final AccountService accountService;

    public MedicalHistoryController(MedicalHistoryPanel view, HistoryService historyService,
                                    AccountService accountService) {
        this.view = view;
        this.historyService = historyService;
        this.accountService = accountService;
        view.setOnShowListener(this::reload);
        view.getRefreshButton().addActionListener(e -> reload());
    }

    private int userId() {
        return SessionManager.getInstance().getCurrentUser().getUserId();
    }

    private void reload() {
        final int userId = userId();
        Async.run(() -> historyService.listHistory(userId), view::setItems, view::showError);
    }
}

package com.clinic.main.QuanTri.controller;

import com.clinic.DungChung.util.Async;
import com.clinic.main.QuanTri.service.StatisticsService;
import com.clinic.main.QuanTri.view.StatisticsPanel;

/** Nạp số liệu thống kê thật từ database khi mở màn hình hoặc bấm "Xem thống kê". */
public class StatisticsController {
    private final StatisticsPanel view;
    private final StatisticsService service;

    public StatisticsController(StatisticsPanel view, StatisticsService service) {
        this.view = view;
        this.service = service;
        view.setOnShowListener(this::load);
        view.getViewButton().addActionListener(e -> load());
    }

    private void load() {
        final java.time.LocalDate from = view.getFrom();
        final java.time.LocalDate to = view.getTo();
        final String group = view.getGroupBy();
        Async.run(() -> service.compute(from, to, group), view::show, view::showError);
    }
}

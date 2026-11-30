package com.clinic.main.QuanTri.model;

import com.clinic.DungChung.model.Service;

/** Một dòng dịch vụ kèm số lần đã được dùng trong lịch hẹn. */
public class ServiceRow {
    public final Service service;
    public final int timesUsed;

    public ServiceRow(Service service, int timesUsed) {
        this.service = service;
        this.timesUsed = timesUsed;
    }
}

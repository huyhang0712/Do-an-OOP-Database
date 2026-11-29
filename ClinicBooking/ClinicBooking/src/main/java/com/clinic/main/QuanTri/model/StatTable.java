package com.clinic.main.QuanTri.model;

import java.util.ArrayList;
import java.util.List;

/** Bảng số liệu thống kê gồm tên cột và các dòng. */
public class StatTable {
    public final String[] columns;
    public final List<Object[]> rows = new ArrayList<>();

    public StatTable(String... columns) {
        this.columns = columns;
    }

    public boolean isEmpty() {
        return rows.isEmpty();
    }
}

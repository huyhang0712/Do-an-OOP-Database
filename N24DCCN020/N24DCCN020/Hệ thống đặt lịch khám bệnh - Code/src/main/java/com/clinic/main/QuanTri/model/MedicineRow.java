package com.clinic.main.QuanTri.model;

import com.clinic.DungChung.model.Medicine;

/** Một dòng thuốc kèm số lần đã được kê trong đơn. */
public class MedicineRow {
    public final Medicine medicine;
    public final int timesPrescribed;

    public MedicineRow(Medicine medicine, int timesPrescribed) {
        this.medicine = medicine;
        this.timesPrescribed = timesPrescribed;
    }
}

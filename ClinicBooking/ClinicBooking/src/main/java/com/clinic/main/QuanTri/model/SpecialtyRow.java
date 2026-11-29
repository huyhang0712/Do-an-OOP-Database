package com.clinic.main.QuanTri.model;

import com.clinic.DungChung.model.Specialty;

/** Một dòng chuyên khoa kèm số bác sĩ đang hoạt động thuộc chuyên khoa. */
public class SpecialtyRow {
    public final Specialty specialty;
    public final int activeDoctors;

    public SpecialtyRow(Specialty specialty, int activeDoctors) {
        this.specialty = specialty;
        this.activeDoctors = activeDoctors;
    }
}

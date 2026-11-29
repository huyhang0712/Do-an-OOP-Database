package com.clinic.main.BenhNhan.dao;

import com.clinic.DungChung.model.Specialty;

import java.util.List;

/**
 * Truy cập bảng SPECIALTY.
 */
public interface SpecialtyDAO {

    /** Các chuyên khoa đang hoạt động, sắp theo tên. */
    List<Specialty> findAllActive();
}

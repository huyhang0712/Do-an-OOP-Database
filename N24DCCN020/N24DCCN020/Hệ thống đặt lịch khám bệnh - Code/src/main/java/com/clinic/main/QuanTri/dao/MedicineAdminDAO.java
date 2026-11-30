package com.clinic.main.QuanTri.dao;

import com.clinic.DungChung.model.Medicine;
import com.clinic.main.QuanTri.model.MedicineRow;
import java.sql.Connection;
import java.util.List;

public interface MedicineAdminDAO {
    List<MedicineRow> search(String keyword);

    Medicine findById(int id);

    /** Đã có thuốc cùng tên và đơn vị tính chưa (không phân biệt hoa thường). */
    boolean existsByNameAndUnit(String name, String unit, int excludeId);

    int insert(Connection conn, Medicine m);

    boolean update(Connection conn, Medicine m);

    boolean setActive(Connection conn, int id, boolean active);
}

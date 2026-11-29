package com.clinic.main.QuanTri.dao;

import com.clinic.DungChung.model.Specialty;
import com.clinic.main.QuanTri.model.SpecialtyRow;
import java.sql.Connection;
import java.util.List;

public interface SpecialtyAdminDAO {
    List<SpecialtyRow> search(String keyword);

    Specialty findById(int id);

    boolean existsByName(String name, int excludeId);

    int insert(Connection conn, String name, String description);

    boolean update(Connection conn, int id, String name, String description);

    boolean setActive(Connection conn, int id, boolean active);

    /** Chuyên khoa có tồn tại và đang hoạt động không (dùng khi gán chuyên khoa cho bác sĩ). */
    boolean isActive(Connection conn, int id);
}

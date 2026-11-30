package com.clinic.main.QuanTri.dao;

import com.clinic.DungChung.model.Service;
import com.clinic.main.QuanTri.model.ServiceRow;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;

public interface ServiceAdminDAO {
    List<ServiceRow> search(String keyword);

    Service findById(int id);

    boolean existsByName(String name, int excludeId);

    int insert(Connection conn, String name, String description, BigDecimal price);

    boolean update(Connection conn, int id, String name, String description, BigDecimal price);

    boolean setActive(Connection conn, int id, boolean active);
}

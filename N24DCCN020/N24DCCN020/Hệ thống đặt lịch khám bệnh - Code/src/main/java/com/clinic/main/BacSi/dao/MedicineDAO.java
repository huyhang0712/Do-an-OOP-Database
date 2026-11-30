package com.clinic.main.BacSi.dao;

import com.clinic.DungChung.model.Medicine;

import java.sql.Connection;
import java.util.List;

/**
 * Truy cập bảng MEDICINE (danh mục thuốc) để bác sĩ tra cứu khi kê đơn. Chỉ trả thuốc đang hoạt động.
 */
public interface MedicineDAO {

    /** Tìm thuốc đang hoạt động theo một phần tên hoặc hoạt chất (rỗng = tất cả), tối đa 100 dòng. */
    List<Medicine> search(String keyword);

    /** Thuốc còn hoạt động trong danh mục không (khóa dòng để không bị vô hiệu hóa giữa chừng khi lưu đơn). */
    boolean existsActive(Connection conn, int medicineId);
}

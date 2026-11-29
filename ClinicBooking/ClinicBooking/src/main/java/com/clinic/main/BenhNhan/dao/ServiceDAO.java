package com.clinic.main.BenhNhan.dao;

import com.clinic.DungChung.model.Service;

import java.util.Collection;
import java.util.List;

/**
 * Truy cập bảng SERVICE. Chỉ trả dịch vụ đang hoạt động.
 */
public interface ServiceDAO {

    List<Service> findAllActive();

    /** Lấy các dịch vụ đang hoạt động theo danh sách mã (mã không hợp lệ/ngừng hoạt động bị bỏ qua). */
    List<Service> findActiveByIds(Collection<Integer> serviceIds);
}

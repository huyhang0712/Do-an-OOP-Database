package com.clinic.main.BenhNhan.dao;

import com.clinic.main.BenhNhan.model.DoctorInfo;

import java.util.List;

/**
 * Truy cập bảng DOCTOR (kèm SPECIALTY). Chỉ trả bác sĩ và chuyên khoa đang hoạt động.
 */
public interface DoctorDAO {

    /**
     * Tìm bác sĩ đang hoạt động.
     *
     * @param specialtyId lọc theo chuyên khoa (null = tất cả)
     * @param keyword     lọc theo một phần họ tên (null/rỗng = không lọc)
     */
    List<DoctorInfo> search(Integer specialtyId, String keyword);

    /** Tìm theo mã; trả null nếu không có hoặc bác sĩ ngừng hoạt động. */
    DoctorInfo findInfoById(int doctorId);
}

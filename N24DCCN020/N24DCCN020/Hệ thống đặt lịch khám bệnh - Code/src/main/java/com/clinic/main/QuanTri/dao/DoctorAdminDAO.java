package com.clinic.main.QuanTri.dao;

import com.clinic.main.QuanTri.model.DoctorInput;
import com.clinic.main.QuanTri.model.DoctorRow;
import java.sql.Connection;
import java.util.List;

public interface DoctorAdminDAO {
    List<DoctorRow> search(String keyword, Integer specialtyId);

    DoctorRow findById(int doctorId);

    DoctorRow findByUserId(Connection conn, int userId);

    int insert(Connection conn, int userId, DoctorInput in);

    boolean update(Connection conn, int doctorId, DoctorInput in);

    boolean setActive(Connection conn, int doctorId, boolean active);

    /** Đồng bộ họ tên của hồ sơ bác sĩ khi Admin đổi họ tên tài khoản. */
    void updateFullNameByUser(Connection conn, int userId, String fullName);

    /** Số lịch hẹn chưa kết thúc ("Đã xác nhận", "Đang khám") của bác sĩ. */
    int countOpenAppointments(Connection conn, int doctorId);
}

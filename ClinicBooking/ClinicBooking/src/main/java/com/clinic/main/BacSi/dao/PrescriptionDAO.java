package com.clinic.main.BacSi.dao;

import com.clinic.DungChung.model.Prescription;
import com.clinic.DungChung.model.PrescriptionDetail;
import com.clinic.main.BacSi.model.PrescriptionPrintData;

import java.sql.Connection;

/**
 * Truy cập PRESCRIPTION và PRESCRIPTION_DETAIL. Mỗi phiếu khám có tối đa một đơn thuốc.
 */
public interface PrescriptionDAO {

    /** Mã đơn thuốc của phiếu khám, khóa dòng (FOR UPDATE); trả null nếu chưa có đơn. */
    Integer findIdByRecordForUpdate(Connection conn, int recordId);

    /** Đơn thuốc đã lưu của lượt khám (kèm các dòng thuốc); trả null nếu chưa có hoặc lượt khám không thuộc bác sĩ. */
    PrescriptionPrintData findByAppointment(int doctorId, int appointmentId);

    /** Thêm đơn thuốc trong transaction của conn; trả về prescription_id vừa sinh. */
    int insert(Connection conn, Prescription prescription);

    /** Cập nhật ghi chú của đơn. */
    void updateNote(Connection conn, int prescriptionId, String note);

    /** Xóa toàn bộ dòng thuốc của đơn (dùng khi bác sĩ lưu lại đơn). */
    void deleteDetails(Connection conn, int prescriptionId);

    /** Thêm một dòng thuốc vào đơn. */
    void insertDetail(Connection conn, PrescriptionDetail detail);
}

package com.clinic.main.BenhNhan.dao;

import com.clinic.main.BenhNhan.model.MedicalHistoryItem;
import com.clinic.main.BenhNhan.model.PrescriptionLine;

import java.util.List;

/**
 * Truy cập MEDICAL_RECORD, PRESCRIPTION, PRESCRIPTION_DETAIL, MEDICINE để xem lịch sử khám.
 */
public interface MedicalRecordDAO {

    /** Các lần khám đã hoàn thành của bệnh nhân (chưa nạp dòng thuốc), mới nhất trước. */
    List<MedicalHistoryItem> findCompletedByPatient(int patientId);

    /** Các dòng thuốc của một đơn thuốc. */
    List<PrescriptionLine> findPrescriptionLines(int prescriptionId);
}

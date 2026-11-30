package com.clinic.main.BacSi.dao;

import com.clinic.main.BacSi.model.PatientSummary;

import java.util.List;

/**
 * Truy cập bảng PATIENT (kèm USER) từ phía bác sĩ: chỉ trả bệnh nhân đã có lịch hẹn với bác sĩ đó.
 */
public interface PatientDAO {

    /** Danh sách bệnh nhân đã có lịch hẹn với bác sĩ, theo họ tên. */
    List<PatientSummary> findByDoctor(int doctorId);

    /** Tìm một bệnh nhân của bác sĩ; trả null nếu bệnh nhân chưa từng có lịch hẹn với bác sĩ này. */
    PatientSummary findByDoctorAndId(int doctorId, int patientId);
}

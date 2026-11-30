package com.clinic.main.BenhNhan.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.main.BenhNhan.dao.MedicalRecordDAO;
import com.clinic.main.BenhNhan.model.MedicalHistoryItem;
import com.clinic.main.BenhNhan.model.PrescriptionLine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Cài đặt MedicalRecordDAO bằng JDBC + PreparedStatement.
 */
public class MedicalRecordDAOImpl extends BaseDAO implements MedicalRecordDAO {

    private static final String SQL_HISTORY =
            "SELECT a.appointment_id, s.work_date, s.start_time, d.full_name AS doctor_name, sp.name AS specialty_name, "
                    + "mr.record_id, mr.symptoms, mr.vital_signs, mr.clinical_note, mr.diagnosis, mr.treatment_plan, "
                    + "mr.lab_results, p.prescription_id, p.presc_date, p.note AS presc_note "
                    + "FROM APPOINTMENT a "
                    + "JOIN SCHEDULE s ON s.schedule_id = a.schedule_id "
                    + "JOIN DOCTOR d ON d.doctor_id = s.doctor_id "
                    + "JOIN SPECIALTY sp ON sp.specialty_id = d.specialty_id "
                    + "LEFT JOIN MEDICAL_RECORD mr ON mr.appointment_id = a.appointment_id "
                    + "LEFT JOIN PRESCRIPTION p ON p.prescription_id = "
                    + "(SELECT MIN(p2.prescription_id) FROM PRESCRIPTION p2 WHERE p2.record_id = mr.record_id) "
                    + "WHERE a.patient_id = ? AND a.status = ? "
                    + "ORDER BY s.work_date DESC, s.start_time DESC";

    private static final String SQL_LINES =
            "SELECT m.name AS medicine_name, pd.quantity, pd.unit, pd.dosage, pd.instruction "
                    + "FROM PRESCRIPTION_DETAIL pd JOIN MEDICINE m ON m.medicine_id = pd.medicine_id "
                    + "WHERE pd.prescription_id = ? ORDER BY pd.detail_id";

    @Override
    public List<MedicalHistoryItem> findCompletedByPatient(int patientId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_HISTORY)) {
            ps.setInt(1, patientId);
            ps.setString(2, AppointmentStatus.COMPLETED.getDbValue());
            List<MedicalHistoryItem> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MedicalHistoryItem m = new MedicalHistoryItem();
                    m.setAppointmentId(rs.getInt("appointment_id"));
                    m.setWorkDate(getLocalDate(rs, "work_date"));
                    m.setStartTime(getLocalTime(rs, "start_time"));
                    m.setDoctorName(rs.getString("doctor_name"));
                    m.setSpecialtyName(rs.getString("specialty_name"));
                    m.setRecordId(rs.getInt("record_id"));
                    m.setSymptoms(rs.getString("symptoms"));
                    m.setVitalSigns(rs.getString("vital_signs"));
                    m.setClinicalNote(rs.getString("clinical_note"));
                    m.setDiagnosis(rs.getString("diagnosis"));
                    m.setTreatmentPlan(rs.getString("treatment_plan"));
                    m.setLabResults(rs.getString("lab_results"));
                    m.setPrescriptionId(rs.getInt("prescription_id"));
                    m.setPrescDate(getLocalDate(rs, "presc_date"));
                    m.setPrescriptionNote(rs.getString("presc_note"));
                    list.add(m);
                }
            }
            return list;
        } catch (SQLException e) {
            throw wrap("đọc lịch sử khám", e);
        }
    }

    @Override
    public List<PrescriptionLine> findPrescriptionLines(int prescriptionId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_LINES)) {
            ps.setInt(1, prescriptionId);
            List<PrescriptionLine> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PrescriptionLine l = new PrescriptionLine();
                    l.setMedicineName(rs.getString("medicine_name"));
                    l.setQuantity(rs.getInt("quantity"));
                    l.setUnit(rs.getString("unit"));
                    l.setDosage(rs.getString("dosage"));
                    l.setInstruction(rs.getString("instruction"));
                    list.add(l);
                }
            }
            return list;
        } catch (SQLException e) {
            throw wrap("đọc đơn thuốc", e);
        }
    }
}

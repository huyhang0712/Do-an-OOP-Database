package com.clinic.main.BacSi.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.exception.DataAccessException;
import com.clinic.DungChung.model.MedicalRecord;
import com.clinic.main.BacSi.dao.MedicalRecordDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Cài đặt MedicalRecordDAO bằng JDBC + PreparedStatement.
 */
public class MedicalRecordDAOImpl extends BaseDAO implements MedicalRecordDAO {

    private static final String SQL_BY_APPOINTMENT =
            "SELECT record_id, appointment_id, symptoms, vital_signs, clinical_note, diagnosis, treatment_plan, "
                    + "lab_results FROM MEDICAL_RECORD WHERE appointment_id = ?";
    private static final String SQL_INSERT =
            "INSERT INTO MEDICAL_RECORD (appointment_id, symptoms, vital_signs, clinical_note, diagnosis, "
                    + "treatment_plan, lab_results) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE MEDICAL_RECORD SET symptoms = ?, vital_signs = ?, clinical_note = ?, diagnosis = ?, "
                    + "treatment_plan = ?, lab_results = ? WHERE appointment_id = ?";

    @Override
    public MedicalRecord findByAppointment(int appointmentId) {
        try (Connection conn = getConnection()) {
            return findByAppointment(conn, appointmentId);
        } catch (SQLException e) {
            throw wrap("đọc phiếu khám", e);
        }
    }

    @Override
    public MedicalRecord findByAppointment(Connection conn, int appointmentId) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_BY_APPOINTMENT)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                MedicalRecord m = new MedicalRecord();
                m.setRecordId(rs.getInt("record_id"));
                m.setAppointmentId(rs.getInt("appointment_id"));
                m.setSymptoms(rs.getString("symptoms"));
                m.setVitalSigns(rs.getString("vital_signs"));
                m.setClinicalNote(rs.getString("clinical_note"));
                m.setDiagnosis(rs.getString("diagnosis"));
                m.setTreatmentPlan(rs.getString("treatment_plan"));
                m.setLabResults(rs.getString("lab_results"));
                return m;
            }
        } catch (SQLException e) {
            throw wrap("đọc phiếu khám", e);
        }
    }

    @Override
    public int insert(Connection conn, MedicalRecord m) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getAppointmentId());
            ps.setString(2, m.getSymptoms());
            ps.setString(3, m.getVitalSigns());
            setNullableString(ps, 4, m.getClinicalNote());
            ps.setString(5, m.getDiagnosis());
            setNullableString(ps, 6, m.getTreatmentPlan());
            setNullableString(ps, 7, m.getLabResults());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new DataAccessException("Không lấy được record_id vừa tạo");
        } catch (SQLException e) {
            throw wrap("thêm phiếu khám", e);
        }
    }

    @Override
    public boolean update(Connection conn, MedicalRecord m) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, m.getSymptoms());
            ps.setString(2, m.getVitalSigns());
            setNullableString(ps, 3, m.getClinicalNote());
            ps.setString(4, m.getDiagnosis());
            setNullableString(ps, 5, m.getTreatmentPlan());
            setNullableString(ps, 6, m.getLabResults());
            ps.setInt(7, m.getAppointmentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("cập nhật phiếu khám", e);
        }
    }
}

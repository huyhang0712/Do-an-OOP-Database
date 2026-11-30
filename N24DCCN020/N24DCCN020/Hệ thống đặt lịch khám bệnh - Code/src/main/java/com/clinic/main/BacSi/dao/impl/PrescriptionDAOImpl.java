package com.clinic.main.BacSi.dao.impl;

import com.clinic.DungChung.dao.BaseDAO;
import com.clinic.DungChung.exception.DataAccessException;
import com.clinic.DungChung.model.Prescription;
import com.clinic.DungChung.model.PrescriptionDetail;
import com.clinic.main.BacSi.dao.PrescriptionDAO;
import com.clinic.main.BacSi.model.PrescriptionLine;
import com.clinic.main.BacSi.model.PrescriptionPrintData;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Cài đặt PrescriptionDAO bằng JDBC + PreparedStatement.
 * Nếu một phiếu khám có nhiều đơn (dữ liệu cũ) thì đơn có prescription_id nhỏ nhất được dùng, giống phía bệnh nhân.
 */
public class PrescriptionDAOImpl extends BaseDAO implements PrescriptionDAO {

    private static final String SQL_ID_BY_RECORD =
            "SELECT TOP (1) prescription_id FROM PRESCRIPTION WITH (UPDLOCK, ROWLOCK, HOLDLOCK) WHERE record_id = ? ORDER BY prescription_id";
    private static final String SQL_HEAD =
            "SELECT TOP (1) p.prescription_id, p.presc_date, p.note, mr.diagnosis, "
                    + "d.full_name AS doctor_name, sp.name AS specialty_name, "
                    + "pt.full_name AS patient_name, pt.dob, pt.gender, s.work_date, s.start_time "
                    + "FROM PRESCRIPTION p "
                    + "JOIN MEDICAL_RECORD mr ON mr.record_id = p.record_id "
                    + "JOIN APPOINTMENT a ON a.appointment_id = mr.appointment_id "
                    + "JOIN SCHEDULE s ON s.schedule_id = a.schedule_id "
                    + "JOIN DOCTOR d ON d.doctor_id = s.doctor_id "
                    + "JOIN SPECIALTY sp ON sp.specialty_id = d.specialty_id "
                    + "JOIN PATIENT pt ON pt.patient_id = a.patient_id "
                    + "WHERE s.doctor_id = ? AND a.appointment_id = ? ORDER BY p.prescription_id";
    private static final String SQL_LINES =
            "SELECT pd.medicine_id, m.name AS medicine_name, pd.quantity, pd.unit, pd.dosage, pd.instruction "
                    + "FROM PRESCRIPTION_DETAIL pd JOIN MEDICINE m ON m.medicine_id = pd.medicine_id "
                    + "WHERE pd.prescription_id = ? ORDER BY pd.detail_id";
    private static final String SQL_INSERT = "INSERT INTO PRESCRIPTION (record_id, presc_date, note) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE_NOTE = "UPDATE PRESCRIPTION SET note = ? WHERE prescription_id = ?";
    private static final String SQL_DELETE_DETAILS = "DELETE FROM PRESCRIPTION_DETAIL WHERE prescription_id = ?";
    private static final String SQL_INSERT_DETAIL =
            "INSERT INTO PRESCRIPTION_DETAIL (prescription_id, medicine_id, quantity, unit, dosage, instruction) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

    @Override
    public Integer findIdByRecordForUpdate(Connection conn, int recordId) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_ID_BY_RECORD)) {
            ps.setInt(1, recordId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        } catch (SQLException e) {
            throw wrap("đọc đơn thuốc của phiếu khám", e);
        }
    }

    @Override
    public PrescriptionPrintData findByAppointment(int doctorId, int appointmentId) {
        try (Connection conn = getConnection()) {
            PrescriptionPrintData data;
            int prescriptionId;
            try (PreparedStatement ps = conn.prepareStatement(SQL_HEAD)) {
                ps.setInt(1, doctorId);
                ps.setInt(2, appointmentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    prescriptionId = rs.getInt("prescription_id");
                    data = new PrescriptionPrintData();
                    data.setDoctorName(rs.getString("doctor_name"));
                    data.setSpecialtyName(rs.getString("specialty_name"));
                    data.setPatientName(rs.getString("patient_name"));
                    data.setPatientDob(getLocalDate(rs, "dob"));
                    data.setPatientGender(rs.getString("gender"));
                    data.setWorkDate(getLocalDate(rs, "work_date"));
                    data.setStartTime(getLocalTime(rs, "start_time"));
                    data.setDiagnosis(rs.getString("diagnosis"));
                    data.setPrescDate(getLocalDate(rs, "presc_date"));
                    data.setNote(rs.getString("note"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_LINES)) {
                ps.setInt(1, prescriptionId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        PrescriptionLine l = new PrescriptionLine();
                        l.setMedicineId(rs.getInt("medicine_id"));
                        l.setMedicineName(rs.getString("medicine_name"));
                        l.setQuantity(rs.getInt("quantity"));
                        l.setUnit(rs.getString("unit"));
                        l.setDosage(rs.getString("dosage"));
                        l.setInstruction(rs.getString("instruction"));
                        data.getLines().add(l);
                    }
                }
            }
            return data;
        } catch (SQLException e) {
            throw wrap("đọc đơn thuốc", e);
        }
    }

    @Override
    public int insert(Connection conn, Prescription p) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getRecordId());
            ps.setDate(2, Date.valueOf(p.getPrescDate()));
            setNullableString(ps, 3, p.getNote());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new DataAccessException("Không lấy được prescription_id vừa tạo");
        } catch (SQLException e) {
            throw wrap("thêm đơn thuốc", e);
        }
    }

    @Override
    public void updateNote(Connection conn, int prescriptionId, String note) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_NOTE)) {
            setNullableString(ps, 1, note);
            ps.setInt(2, prescriptionId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("cập nhật ghi chú đơn thuốc", e);
        }
    }

    @Override
    public void deleteDetails(Connection conn, int prescriptionId) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE_DETAILS)) {
            ps.setInt(1, prescriptionId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("xóa dòng thuốc của đơn", e);
        }
    }

    @Override
    public void insertDetail(Connection conn, PrescriptionDetail d) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_DETAIL)) {
            ps.setInt(1, d.getPrescriptionId());
            ps.setInt(2, d.getMedicineId());
            ps.setInt(3, d.getQuantity());
            setNullableString(ps, 4, d.getUnit());
            setNullableString(ps, 5, d.getDosage());
            setNullableString(ps, 6, d.getInstruction());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("thêm dòng thuốc vào đơn", e);
        }
    }
}

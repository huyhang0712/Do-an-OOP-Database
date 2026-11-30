package com.clinic.main.BacSi.service;

import com.clinic.DungChung.exception.BusinessException;
import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.model.AppointmentHistory;
import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.DungChung.model.MedicalRecord;
import com.clinic.DungChung.model.Medicine;
import com.clinic.DungChung.model.Prescription;
import com.clinic.DungChung.model.PrescriptionDetail;
import com.clinic.DungChung.util.TransactionManager;
import com.clinic.DungChung.util.Validator;
import com.clinic.main.BacSi.dao.AppointmentDAO;
import com.clinic.main.BacSi.dao.AppointmentHistoryDAO;
import com.clinic.main.BacSi.dao.MedicalRecordDAO;
import com.clinic.main.BacSi.dao.MedicineDAO;
import com.clinic.main.BacSi.dao.PrescriptionDAO;
import com.clinic.main.BacSi.dao.impl.AppointmentDAOImpl;
import com.clinic.main.BacSi.dao.impl.AppointmentHistoryDAOImpl;
import com.clinic.main.BacSi.dao.impl.MedicalRecordDAOImpl;
import com.clinic.main.BacSi.dao.impl.MedicineDAOImpl;
import com.clinic.main.BacSi.dao.impl.PrescriptionDAOImpl;
import com.clinic.main.BacSi.model.DoctorAppointment;
import com.clinic.main.BacSi.model.PrescriptionLine;
import com.clinic.main.BacSi.model.PrescriptionPrintData;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Khám bệnh: ghi phiếu khám, kê đơn thuốc và hoàn thành lượt khám. Chỉ thao tác được với lịch hẹn của chính bác sĩ
 * và chỉ khi lịch ở trạng thái "Đang khám". Phiếu khám phải đủ triệu chứng, sinh hiệu và chẩn đoán trước khi hoàn thành.
 */
public class ExaminationService {

    private static final int MAX_NOTE_LENGTH = 500;

    private final AppointmentDAO appointmentDAO;
    private final AppointmentHistoryDAO historyDAO;
    private final MedicalRecordDAO recordDAO;
    private final PrescriptionDAO prescriptionDAO;
    private final MedicineDAO medicineDAO;
    private final ProfileService profileService;

    public ExaminationService() {
        this(new AppointmentDAOImpl(), new AppointmentHistoryDAOImpl(), new MedicalRecordDAOImpl(),
                new PrescriptionDAOImpl(), new MedicineDAOImpl(), new ProfileService());
    }

    public ExaminationService(AppointmentDAO appointmentDAO, AppointmentHistoryDAO historyDAO,
                              MedicalRecordDAO recordDAO, PrescriptionDAO prescriptionDAO,
                              MedicineDAO medicineDAO, ProfileService profileService) {
        this.appointmentDAO = appointmentDAO;
        this.historyDAO = historyDAO;
        this.recordDAO = recordDAO;
        this.prescriptionDAO = prescriptionDAO;
        this.medicineDAO = medicineDAO;
        this.profileService = profileService;
    }

    /** Phiếu khám của lịch hẹn (null nếu chưa có). */
    public MedicalRecord getRecord(int userId, int appointmentId) throws ServiceException {
        int doctorId = doctorId(userId);
        if (appointmentDAO.findById(doctorId, appointmentId) == null) {
            throw new BusinessException("Không tìm thấy lịch hẹn.");
        }
        return recordDAO.findByAppointment(appointmentId);
    }

    /** Lưu (thêm mới hoặc cập nhật) phiếu khám. Triệu chứng, sinh hiệu và chẩn đoán là bắt buộc. */
    public void saveRecord(int userId, int appointmentId, MedicalRecord input) throws ServiceException {
        if (input == null || Validator.isBlank(input.getSymptoms())) {
            throw new ValidationException("Vui lòng nhập triệu chứng.");
        }
        if (Validator.isBlank(input.getVitalSigns())) {
            throw new ValidationException("Vui lòng nhập chỉ số sinh hiệu.");
        }
        if (Validator.isBlank(input.getDiagnosis())) {
            throw new ValidationException("Vui lòng nhập chẩn đoán.");
        }
        final MedicalRecord record = new MedicalRecord();
        record.setAppointmentId(appointmentId);
        record.setSymptoms(input.getSymptoms().trim());
        record.setVitalSigns(input.getVitalSigns().trim());
        record.setDiagnosis(input.getDiagnosis().trim());
        record.setClinicalNote(input.getClinicalNote());
        record.setTreatmentPlan(input.getTreatmentPlan());
        record.setLabResults(input.getLabResults());

        final int doctorId = doctorId(userId);
        TransactionManager.execute(conn -> {
            lockInProgress(conn, doctorId, appointmentId, "Chỉ ghi phiếu khám khi lịch hẹn đang ở trạng thái \"Đang khám\".");
            if (recordDAO.findByAppointment(conn, appointmentId) == null) {
                recordDAO.insert(conn, record);
            } else {
                recordDAO.update(conn, record);
            }
            return null;
        });
    }

    /** Hoàn thành lượt khám: "Đang khám" → "Hoàn thành", yêu cầu phiếu khám đã đủ các mục bắt buộc. */
    public void complete(int userId, int appointmentId) throws ServiceException {
        final int doctorId = doctorId(userId);
        TransactionManager.execute(conn -> {
            lockInProgress(conn, doctorId, appointmentId, "Chỉ hoàn thành được lượt khám đang ở trạng thái \"Đang khám\".");
            MedicalRecord record = recordDAO.findByAppointment(conn, appointmentId);
            if (record == null || Validator.isBlank(record.getSymptoms()) || Validator.isBlank(record.getVitalSigns())
                    || Validator.isBlank(record.getDiagnosis())) {
                throw new BusinessException("Cần lưu phiếu khám đủ triệu chứng, sinh hiệu và chẩn đoán trước khi hoàn thành.");
            }
            if (!appointmentDAO.updateStatus(conn, appointmentId, AppointmentStatus.IN_PROGRESS,
                    AppointmentStatus.COMPLETED)) {
                throw new BusinessException("Lịch hẹn vừa được thay đổi, vui lòng tải lại danh sách.");
            }
            AppointmentHistory h = new AppointmentHistory();
            h.setAppointmentId(appointmentId);
            h.setChangedId(userId);
            h.setOldStatus(AppointmentStatus.IN_PROGRESS);
            h.setNewStatus(AppointmentStatus.COMPLETED);
            h.setReason("Bác sĩ hoàn tất hồ sơ khám.");
            historyDAO.insert(conn, h);
            return null;
        });
    }

    /** Tra cứu thuốc đang hoạt động theo tên hoặc hoạt chất. */
    public List<Medicine> searchMedicines(String keyword) {
        return medicineDAO.search(keyword);
    }

    /** Đơn thuốc đã lưu của lượt khám để chỉnh sửa; trả null nếu chưa có đơn. */
    public PrescriptionPrintData findPrescription(int userId, int appointmentId) throws ServiceException {
        return prescriptionDAO.findByAppointment(doctorId(userId), appointmentId);
    }

    /** Đơn thuốc đã lưu để in; báo lỗi nếu lượt khám chưa có đơn. */
    public PrescriptionPrintData getPrescriptionForPrint(int userId, int appointmentId) throws ServiceException {
        PrescriptionPrintData data = findPrescription(userId, appointmentId);
        if (data == null) {
            throw new BusinessException("Lượt khám này chưa có đơn thuốc đã lưu để in.");
        }
        return data;
    }

    /**
     * Lưu đơn thuốc của phiếu khám (thay toàn bộ các dòng thuốc nếu đã có đơn). Đơn cần ít nhất một thuốc,
     * mỗi thuốc chỉ xuất hiện một lần, số lượng dương, đủ đơn vị, liều dùng và hướng dẫn.
     */
    public void savePrescription(int userId, int appointmentId, String note, List<PrescriptionLine> lines)
            throws ServiceException {
        if (lines == null || lines.isEmpty()) {
            throw new ValidationException("Đơn thuốc phải có ít nhất một thuốc.");
        }
        if (note != null && note.trim().length() > MAX_NOTE_LENGTH) {
            throw new ValidationException("Ghi chú đơn thuốc tối đa " + MAX_NOTE_LENGTH + " ký tự.");
        }
        Set<Integer> ids = new HashSet<>();
        for (PrescriptionLine line : lines) {
            if (line.getQuantity() <= 0) {
                throw new ValidationException("Số lượng thuốc phải lớn hơn 0.");
            }
            if (Validator.isBlank(line.getUnit())) {
                throw new ValidationException("Đơn vị thuốc không được để trống.");
            }
            if (Validator.isBlank(line.getDosage())) {
                throw new ValidationException("Liều dùng không được để trống.");
            }
            if (Validator.isBlank(line.getInstruction())) {
                throw new ValidationException("Hướng dẫn sử dụng không được để trống.");
            }
            if (!ids.add(line.getMedicineId())) {
                throw new ValidationException("Mỗi thuốc chỉ được thêm một lần trong đơn.");
            }
        }

        final int doctorId = doctorId(userId);
        TransactionManager.execute(conn -> {
            lockInProgress(conn, doctorId, appointmentId, "Chỉ kê đơn khi lịch hẹn đang ở trạng thái \"Đang khám\".");
            MedicalRecord record = recordDAO.findByAppointment(conn, appointmentId);
            if (record == null) {
                throw new BusinessException("Hãy lưu phiếu khám trước khi kê đơn thuốc.");
            }
            for (PrescriptionLine line : lines) {
                if (!medicineDAO.existsActive(conn, line.getMedicineId())) {
                    throw new BusinessException("Thuốc \"" + line.getMedicineName()
                            + "\" không còn hoạt động trong danh mục, vui lòng chọn thuốc khác.");
                }
            }
            Integer prescriptionId = prescriptionDAO.findIdByRecordForUpdate(conn, record.getRecordId());
            if (prescriptionId == null) {
                Prescription p = new Prescription();
                p.setRecordId(record.getRecordId());
                p.setPrescDate(LocalDate.now());
                p.setNote(note);
                prescriptionId = prescriptionDAO.insert(conn, p);
            } else {
                prescriptionDAO.updateNote(conn, prescriptionId, note);
                prescriptionDAO.deleteDetails(conn, prescriptionId);
            }
            for (PrescriptionLine line : lines) {
                PrescriptionDetail d = new PrescriptionDetail();
                d.setPrescriptionId(prescriptionId);
                d.setMedicineId(line.getMedicineId());
                d.setQuantity(line.getQuantity());
                d.setUnit(line.getUnit().trim());
                d.setDosage(line.getDosage().trim());
                d.setInstruction(line.getInstruction().trim());
                prescriptionDAO.insertDetail(conn, d);
            }
            return null;
        });
    }

    // ---------------------------------------------------------------------- helpers

    private int doctorId(int userId) throws ServiceException {
        return profileService.requireDoctor(userId).getDoctor().getDoctorId();
    }

    /** Đọc và khóa lịch hẹn; phải thuộc bác sĩ này và đang "Đang khám". */
    private DoctorAppointment lockInProgress(java.sql.Connection conn, int doctorId, int appointmentId,
                                             String wrongStatusMessage) throws BusinessException {
        DoctorAppointment info = appointmentDAO.findForUpdate(conn, doctorId, appointmentId);
        if (info == null) {
            throw new BusinessException("Không tìm thấy lịch hẹn.");
        }
        if (info.getStatus() != AppointmentStatus.IN_PROGRESS) {
            throw new BusinessException(wrongStatusMessage);
        }
        return info;
    }
}

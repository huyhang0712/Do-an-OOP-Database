package com.clinic.main.BenhNhan.service;

import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.model.Patient;
import com.clinic.main.BenhNhan.dao.MedicalRecordDAO;
import com.clinic.main.BenhNhan.dao.impl.MedicalRecordDAOImpl;
import com.clinic.main.BenhNhan.model.MedicalHistoryItem;

import java.util.List;

/**
 * Xem lịch sử khám kèm kết quả và đơn thuốc. Chỉ trả các lần khám đã hoàn thành của chính bệnh nhân.
 */
public class HistoryService {

    private final MedicalRecordDAO medicalRecordDAO;
    private final AccountService accountService;

    public HistoryService() {
        this(new MedicalRecordDAOImpl(), new AccountService());
    }

    public HistoryService(MedicalRecordDAO medicalRecordDAO, AccountService accountService) {
        this.medicalRecordDAO = medicalRecordDAO;
        this.accountService = accountService;
    }

    public List<MedicalHistoryItem> listHistory(int userId) throws ServiceException {
        Patient patient = accountService.requirePatient(userId);
        List<MedicalHistoryItem> items = medicalRecordDAO.findCompletedByPatient(patient.getPatientId());
        for (MedicalHistoryItem item : items) {
            if (item.hasPrescription()) {
                item.setPrescriptionLines(medicalRecordDAO.findPrescriptionLines(item.getPrescriptionId()));
            }
        }
        return items;
    }
}

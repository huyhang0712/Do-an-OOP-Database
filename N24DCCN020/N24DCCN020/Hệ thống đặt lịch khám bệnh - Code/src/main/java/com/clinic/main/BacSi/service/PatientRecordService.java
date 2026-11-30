package com.clinic.main.BacSi.service;

import com.clinic.DungChung.exception.BusinessException;
import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.model.MedicalRecord;
import com.clinic.main.BacSi.dao.AppointmentDAO;
import com.clinic.main.BacSi.dao.MedicalRecordDAO;
import com.clinic.main.BacSi.dao.PatientDAO;
import com.clinic.main.BacSi.dao.impl.AppointmentDAOImpl;
import com.clinic.main.BacSi.dao.impl.MedicalRecordDAOImpl;
import com.clinic.main.BacSi.dao.impl.PatientDAOImpl;
import com.clinic.main.BacSi.model.DoctorAppointment;
import com.clinic.main.BacSi.model.PatientSummary;
import com.clinic.main.BacSi.model.PatientVisit;

import java.util.ArrayList;
import java.util.List;

/**
 * Hồ sơ và lịch sử khám của bệnh nhân dưới góc nhìn bác sĩ. Bác sĩ chỉ xem được bệnh nhân đã có lịch hẹn với mình
 * và chỉ thấy các lần hẹn của chính mình.
 */
public class PatientRecordService {

    /** Thông tin bệnh nhân cùng các lần hẹn (kèm phiếu khám) với bác sĩ này. */
    public static final class Detail {
        private final PatientSummary patient;
        private final List<PatientVisit> visits;

        public Detail(PatientSummary patient, List<PatientVisit> visits) {
            this.patient = patient;
            this.visits = visits;
        }

        public PatientSummary getPatient() {
            return patient;
        }

        public List<PatientVisit> getVisits() {
            return visits;
        }
    }

    private final PatientDAO patientDAO;
    private final AppointmentDAO appointmentDAO;
    private final MedicalRecordDAO recordDAO;
    private final ProfileService profileService;

    public PatientRecordService() {
        this(new PatientDAOImpl(), new AppointmentDAOImpl(), new MedicalRecordDAOImpl(), new ProfileService());
    }

    public PatientRecordService(PatientDAO patientDAO, AppointmentDAO appointmentDAO, MedicalRecordDAO recordDAO,
                                ProfileService profileService) {
        this.patientDAO = patientDAO;
        this.appointmentDAO = appointmentDAO;
        this.recordDAO = recordDAO;
        this.profileService = profileService;
    }

    /** Bệnh nhân đã có lịch hẹn với bác sĩ đang đăng nhập. */
    public List<PatientSummary> listPatients(int userId) throws ServiceException {
        return patientDAO.findByDoctor(doctorId(userId));
    }

    /** Hồ sơ một bệnh nhân và lịch sử các lần hẹn với bác sĩ, mới nhất trước. */
    public Detail getDetail(int userId, int patientId) throws ServiceException {
        int doctorId = doctorId(userId);
        PatientSummary patient = patientDAO.findByDoctorAndId(doctorId, patientId);
        if (patient == null) {
            throw new BusinessException("Bác sĩ chỉ xem được bệnh nhân đã có lịch hẹn với mình.");
        }
        List<PatientVisit> visits = new ArrayList<>();
        for (DoctorAppointment a : appointmentDAO.findByDoctorAndPatient(doctorId, patientId)) {
            PatientVisit v = new PatientVisit();
            v.setAppointment(a);
            if (a.hasRecord()) {
                MedicalRecord record = recordDAO.findByAppointment(a.getAppointmentId());
                v.setRecord(record);
            }
            visits.add(v);
        }
        return new Detail(patient, visits);
    }

    private int doctorId(int userId) throws ServiceException {
        return profileService.requireDoctor(userId).getDoctor().getDoctorId();
    }
}

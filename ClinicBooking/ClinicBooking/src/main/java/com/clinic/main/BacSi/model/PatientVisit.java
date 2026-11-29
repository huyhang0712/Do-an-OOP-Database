package com.clinic.main.BacSi.model;

import com.clinic.DungChung.model.MedicalRecord;

/**
 * Một lần hẹn của bệnh nhân với bác sĩ kèm phiếu khám (null nếu chưa có phiếu).
 */
public class PatientVisit {

    private DoctorAppointment appointment;
    private MedicalRecord record;

    public DoctorAppointment getAppointment() { return appointment; }
    public void setAppointment(DoctorAppointment appointment) { this.appointment = appointment; }

    public MedicalRecord getRecord() { return record; }
    public void setRecord(MedicalRecord record) { this.record = record; }

}

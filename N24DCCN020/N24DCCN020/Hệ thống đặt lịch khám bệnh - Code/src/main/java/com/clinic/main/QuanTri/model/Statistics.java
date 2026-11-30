package com.clinic.main.QuanTri.model;

/** Kết quả thống kê trong một khoảng ngày. */
public class Statistics {
    public StatTable appointmentsByPeriod;
    public StatTable visitsByDoctor;
    public StatTable visitsBySpecialty;
    public int totalAppointments;
    public int totalCompleted;
    public int totalCancelled;
    public int totalPatientsAll;
    public int patientsExamined;
}

package com.clinic.DungChung.controller;

import com.clinic.DungChung.model.Role;
import com.clinic.DungChung.view.component.MenuItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Định nghĩa danh sách menu theo vai trò (theo các phân hệ trong yêu cầu đồ án).
 */
public final class MenuFactory {

    // ---- Khóa menu: Bệnh nhân
    public static final String PATIENT_HOME = "patient.home";
    public static final String PATIENT_FIND_DOCTOR = "patient.findDoctor";
    public static final String PATIENT_BOOKING = "patient.booking";
    public static final String PATIENT_APPOINTMENTS = "patient.appointments";
    public static final String PATIENT_HISTORY = "patient.history";
    public static final String PATIENT_PROFILE = "patient.profile";

    // ---- Khóa menu: Bác sĩ
    public static final String DOCTOR_SCHEDULE = "doctor.schedule";
    public static final String DOCTOR_EXAM_LIST = "doctor.examList";
    public static final String DOCTOR_PATIENT_HISTORY = "doctor.patientHistory";
    public static final String DOCTOR_PROFILE = "doctor.profile";

    // ---- Khóa menu: Quản trị viên
    public static final String ADMIN_STATISTICS = "admin.statistics";
    public static final String ADMIN_ACCOUNTS = "admin.accounts";
    public static final String ADMIN_DOCTORS = "admin.doctors";
    public static final String ADMIN_SPECIALTIES = "admin.specialties";
    public static final String ADMIN_SERVICES = "admin.services";
    public static final String ADMIN_MEDICINES = "admin.medicines";
    public static final String ADMIN_CONFIG = "admin.config";
    public static final String ADMIN_PROFILE = "admin.profile";

    private MenuFactory() {
    }

    public static List<MenuItem> forRole(Role role) {
        List<MenuItem> items = new ArrayList<>();
        switch (role) {
            case PATIENT:
                items.add(new MenuItem(PATIENT_HOME, "Trang chủ"));
                items.add(new MenuItem(PATIENT_FIND_DOCTOR, "Tìm bác sĩ"));
                items.add(new MenuItem(PATIENT_BOOKING, "Đặt lịch khám"));
                items.add(new MenuItem(PATIENT_APPOINTMENTS, "Lịch hẹn của tôi"));
                items.add(new MenuItem(PATIENT_HISTORY, "Lịch sử khám & đơn thuốc"));
                items.add(new MenuItem(PATIENT_PROFILE, "Thông tin cá nhân"));
                break;
            case DOCTOR:
                items.add(new MenuItem(DOCTOR_SCHEDULE, "Lịch làm việc"));
                items.add(new MenuItem(DOCTOR_EXAM_LIST, "Danh sách bệnh nhân"));
                items.add(new MenuItem(DOCTOR_PATIENT_HISTORY, "Lịch sử khám"));
                items.add(new MenuItem(DOCTOR_PROFILE, "Thông tin cá nhân"));
                break;
            case ADMIN:
                items.add(new MenuItem(ADMIN_STATISTICS, "Thống kê"));
                items.add(new MenuItem(ADMIN_ACCOUNTS, "Quản lý tài khoản"));
                items.add(new MenuItem(ADMIN_DOCTORS, "Quản lý bác sĩ"));
                items.add(new MenuItem(ADMIN_SPECIALTIES, "Quản lý chuyên khoa"));
                items.add(new MenuItem(ADMIN_SERVICES, "Quản lý dịch vụ"));
                items.add(new MenuItem(ADMIN_MEDICINES, "Quản lý thuốc"));
                items.add(new MenuItem(ADMIN_CONFIG, "Cấu hình hệ thống"));
                items.add(new MenuItem(ADMIN_PROFILE, "Thông tin cá nhân"));
                break;
            default:
                break;
        }
        return items;
    }
}

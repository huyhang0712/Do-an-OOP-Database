package com.clinic.DungChung.controller;

import com.clinic.DungChung.view.component.ListScreenPanel;
import com.clinic.main.QuanTri.controller.AccountController;
import com.clinic.main.QuanTri.controller.AdminProfileController;
import com.clinic.main.QuanTri.controller.ConfigController;
import com.clinic.main.QuanTri.controller.DoctorController;
import com.clinic.main.QuanTri.controller.MedicineController;
import com.clinic.main.QuanTri.controller.ServiceController;
import com.clinic.main.QuanTri.controller.SpecialtyController;
import com.clinic.main.QuanTri.controller.StatisticsController;
import com.clinic.main.QuanTri.service.CatalogAdminService;
import com.clinic.main.QuanTri.service.ConfigAdminService;
import com.clinic.main.QuanTri.service.DoctorAdminService;
import com.clinic.main.QuanTri.service.StatisticsService;
import com.clinic.main.QuanTri.view.AdminProfilePanel;
import com.clinic.main.QuanTri.view.ConfigPanel;
import com.clinic.main.QuanTri.view.StatisticsPanel;
import com.clinic.DungChung.dao.UserDAO;
import com.clinic.DungChung.dao.impl.UserDAOImpl;
import com.clinic.DungChung.service.AuthService;
import com.clinic.DungChung.view.component.ContentPanel;
import com.clinic.DungChung.view.component.MenuItem;
import com.clinic.DungChung.view.component.PlaceholderPanel;
import com.clinic.main.BacSi.controller.DoctorProfileController;
import com.clinic.main.BacSi.controller.DoctorScheduleController;
import com.clinic.main.BacSi.controller.ExamListController;
import com.clinic.main.BacSi.controller.PatientHistoryController;
import com.clinic.main.BacSi.service.ExaminationService;
import com.clinic.main.BacSi.service.PatientRecordService;
import com.clinic.main.BacSi.service.ProfileService;
import com.clinic.main.BacSi.service.ScheduleService;
import com.clinic.main.BacSi.view.DoctorProfilePanel;
import com.clinic.main.BacSi.view.DoctorSchedulePanel;
import com.clinic.main.BacSi.view.ExamListPanel;
import com.clinic.main.BacSi.view.PatientHistoryPanel;
import com.clinic.main.BenhNhan.controller.BookingController;
import com.clinic.main.BenhNhan.controller.LookupController;
import com.clinic.main.BenhNhan.controller.MedicalHistoryController;
import com.clinic.main.BenhNhan.controller.MyAppointmentsController;
import com.clinic.main.BenhNhan.controller.PatientHomeController;
import com.clinic.main.BenhNhan.controller.PatientProfileController;
import com.clinic.main.BenhNhan.service.AccountService;
import com.clinic.main.BenhNhan.service.AppointmentManagementService;
import com.clinic.main.BenhNhan.service.BookingService;
import com.clinic.main.BenhNhan.service.CatalogService;
import com.clinic.main.BenhNhan.service.HistoryService;
import com.clinic.main.BenhNhan.view.BookingPanel;
import com.clinic.main.BenhNhan.view.LookupPanel;
import com.clinic.main.BenhNhan.view.MedicalHistoryPanel;
import com.clinic.main.BenhNhan.view.MyAppointmentsPanel;
import com.clinic.main.BenhNhan.view.PatientHomePanel;
import com.clinic.main.BenhNhan.view.PatientProfilePanel;
import com.clinic.main.QuanTri.service.UserService;

/**
 * Tạo panel cho từng mục menu. Khi xây dựng một chức năng mới, chỉ cần thêm một nhánh "case"
 * ở đây để thay PlaceholderPanel bằng panel thật; không phải sửa MainFrame hay MainController.
 */
public final class PanelFactory {

    private PanelFactory() {
    }

    public static ContentPanel create(MenuItem item) {
        switch (item.getKey()) {
            case MenuFactory.ADMIN_STATISTICS:
                return createAdminStatistics();
            case MenuFactory.ADMIN_ACCOUNTS:
                return createAdminAccounts();
            case MenuFactory.ADMIN_DOCTORS:
                return createAdminDoctors();
            case MenuFactory.ADMIN_SPECIALTIES:
                return createAdminSpecialties();
            case MenuFactory.ADMIN_SERVICES:
                return createAdminServices();
            case MenuFactory.ADMIN_MEDICINES:
                return createAdminMedicines();
            case MenuFactory.ADMIN_CONFIG:
                return createAdminConfig();
            case MenuFactory.ADMIN_PROFILE:
                return createAdminProfile();
            case MenuFactory.PATIENT_HOME:
                return createHome();
            case MenuFactory.PATIENT_FIND_DOCTOR:
                return createLookup();
            case MenuFactory.PATIENT_BOOKING:
                return createBooking();
            case MenuFactory.PATIENT_APPOINTMENTS:
                return createAppointments();
            case MenuFactory.PATIENT_HISTORY:
                return createHistory();
            case MenuFactory.PATIENT_PROFILE:
                return createProfile();

            case MenuFactory.DOCTOR_SCHEDULE:
                return createDoctorSchedule();
            case MenuFactory.DOCTOR_EXAM_LIST:
                return createDoctorExamList();
            case MenuFactory.DOCTOR_PATIENT_HISTORY:
                return createDoctorPatientHistory();
            case MenuFactory.DOCTOR_PROFILE:
                return createDoctorProfile();

            default:
                return new PlaceholderPanel(item.getTitle());
        }
    }

    private static ContentPanel createAdminStatistics() {
        StatisticsPanel view = new StatisticsPanel();
        new StatisticsController(view, new StatisticsService());
        return view;
    }

    private static ContentPanel createAdminAccounts() {
        ListScreenPanel view = new ListScreenPanel("Quản lý tài khoản",
                "Tìm theo họ tên, email hoặc SĐT. Bác sĩ được tạo ở mục \"Quản lý bác sĩ\".",
                new String[]{"ID", "Họ tên", "Email", "Số điện thoại", "Vai trò", "Trạng thái"},
                new int[]{50, 200, 220, 120, 120, 100}, true);
        new AccountController(view, new UserService(), new CatalogAdminService());
        return view;
    }

    private static ContentPanel createAdminDoctors() {
        ListScreenPanel view = new ListScreenPanel("Quản lý bác sĩ",
                "Tạo tài khoản + hồ sơ bác sĩ, phân công chuyên khoa, bật/tắt hoạt động.",
                new String[]{"ID", "Họ tên", "Chuyên khoa", "Email", "SĐT", "Phí khám", "Kinh nghiệm", "Hoạt động",
                        "Tài khoản"},
                new int[]{40, 160, 120, 170, 100, 90, 80, 100, 100}, true);
        new DoctorController(view, new DoctorAdminService(), new CatalogAdminService());
        return view;
    }

    private static ContentPanel createAdminSpecialties() {
        ListScreenPanel view = new ListScreenPanel("Quản lý chuyên khoa", "",
                new String[]{"ID", "Tên chuyên khoa", "Mô tả", "Bác sĩ hoạt động", "Trạng thái"},
                new int[]{50, 200, 380, 110, 120}, true);
        new SpecialtyController(view, new CatalogAdminService());
        return view;
    }

    private static ContentPanel createAdminServices() {
        ListScreenPanel view = new ListScreenPanel("Quản lý dịch vụ & giá", "",
                new String[]{"ID", "Tên dịch vụ", "Mô tả", "Giá", "Đã dùng (lần)", "Trạng thái"},
                new int[]{50, 220, 280, 100, 90, 120}, true);
        new ServiceController(view, new CatalogAdminService());
        return view;
    }

    private static ContentPanel createAdminMedicines() {
        ListScreenPanel view = new ListScreenPanel("Quản lý danh mục thuốc", "",
                new String[]{"ID", "Tên thuốc", "Hoạt chất", "Đơn vị", "Giá", "Hướng dẫn", "Đã kê (lần)", "Trạng thái"},
                new int[]{50, 180, 140, 60, 80, 220, 80, 110}, true);
        new MedicineController(view, new CatalogAdminService());
        return view;
    }

    private static ContentPanel createAdminConfig() {
        ConfigPanel view = new ConfigPanel();
        new ConfigController(view, new ConfigAdminService());
        return view;
    }

    private static ContentPanel createAdminProfile() {
        AdminProfilePanel view = new AdminProfilePanel();
        new AdminProfileController(view, new UserService(), new AuthService());
        return view;
    }

    private static ContentPanel createHome() {
        PatientHomePanel view = new PatientHomePanel();
        new PatientHomeController(view, new AppointmentManagementService());
        return view;
    }

    private static ContentPanel createLookup() {
        LookupPanel view = new LookupPanel();
        new LookupController(view, new CatalogService());
        return view;
    }

    private static ContentPanel createBooking() {
        BookingPanel view = new BookingPanel();
        new BookingController(view, new CatalogService(), new BookingService());
        return view;
    }

    private static ContentPanel createAppointments() {
        MyAppointmentsPanel view = new MyAppointmentsPanel();
        new MyAppointmentsController(view, new AppointmentManagementService());
        return view;
    }

    private static ContentPanel createHistory() {
        MedicalHistoryPanel view = new MedicalHistoryPanel();
        new MedicalHistoryController(view, new HistoryService(), new AccountService());
        return view;
    }

    private static ContentPanel createProfile() {
        PatientProfilePanel view = new PatientProfilePanel();
        new PatientProfileController(view, new AccountService(), new AuthService());
        return view;
    }

    private static ContentPanel createDoctorSchedule() {
        DoctorSchedulePanel view = new DoctorSchedulePanel();
        new DoctorScheduleController(view, new ScheduleService());
        return view;
    }

    private static ContentPanel createDoctorExamList() {
        ExamListPanel view = new ExamListPanel();
        new ExamListController(view, new com.clinic.main.BacSi.service.AppointmentManagementService(),
                new ExaminationService(), new PatientRecordService());
        return view;
    }

    private static ContentPanel createDoctorPatientHistory() {
        PatientHistoryPanel view = new PatientHistoryPanel();
        new PatientHistoryController(view, new PatientRecordService());
        return view;
    }

    private static ContentPanel createDoctorProfile() {
        DoctorProfilePanel view = new DoctorProfilePanel();
        new DoctorProfileController(view, new ProfileService(), new AuthService());
        return view;
    }
}

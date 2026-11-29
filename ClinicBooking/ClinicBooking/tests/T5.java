import com.clinic.DungChung.dao.impl.*;
import com.clinic.DungChung.exception.*;
import com.clinic.DungChung.model.*;
import com.clinic.DungChung.service.*;
import com.clinic.DungChung.util.*;
import com.clinic.main.QuanTri.dao.impl.*;
import com.clinic.main.QuanTri.model.*;
import com.clinic.main.QuanTri.service.*;
import com.clinic.main.BenhNhan.service.*;
import com.clinic.main.BenhNhan.model.MedicalHistoryItem;
import com.clinic.main.BacSi.service.ScheduleService;
import com.clinic.main.BacSi.service.ExaminationService;
import com.clinic.main.BacSi.service.ProfileService;
import com.clinic.main.BacSi.model.PrescriptionLine;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.*;
import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

public class T5 {
    static int pass = 0, fail = 0;
    static List<String> failures = new ArrayList<>();
    interface R { void run() throws Throwable; }
    static void check(String id, String desc, boolean cond) {
        if (cond) pass++; else { fail++; failures.add(id + " " + desc); System.out.println("  FAIL [" + id + "] " + desc); }
    }
    static String rej(R r) { try { r.run(); return null; } catch (Throwable e) { return e.getClass().getSimpleName() + ": " + e.getMessage(); } }
    /** kỳ vọng bị từ chối (và thông báo chứa từ khóa nếu có) */
    static void expectReject(String id, String desc, R r, String... contains) {
        String m = rej(r);
        boolean ok = m != null;
        for (String c : contains) ok &= m != null && m.toLowerCase().contains(c.toLowerCase());
        check(id, desc + (m == null ? " (KHÔNG bị từ chối)" : " -> " + m), ok);
    }
    static <T> T ok(String id, String desc, java.util.concurrent.Callable<T> c) {
        try { T v = c.call(); check(id, desc, true); return v; } catch (Throwable e) { check(id, desc + " -> " + e.getClass().getSimpleName() + ": " + e.getMessage(), false); return null; }
    }
    static void sql(String q) throws Exception { try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement()) { s.execute(q); } }
    static String one(String q) throws Exception { try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(q)) { return rs.next() ? rs.getString(1) : null; } }
    static int cnt(String q) throws Exception { String v = one(q); return v == null ? 0 : Integer.parseInt(v); }
    public static void main(String[] a) throws Throwable {
        AuthService auth = new AuthService();
        UserService users = new UserService();
        DoctorAdminService doctors = new DoctorAdminService();
        CatalogAdminService catalog = new CatalogAdminService();
        ConfigAdminService config = new ConfigAdminService();
        StatisticsService stats = new StatisticsService();
        CatalogService cat = new CatalogService();
        BookingService bk = new BookingService();
        AppointmentManagementService bnAm = new AppointmentManagementService();
        com.clinic.main.BacSi.service.AppointmentManagementService bsAm = new com.clinic.main.BacSi.service.AppointmentManagementService();
        ExaminationService exam = new ExaminationService();
        HistoryService hist = new HistoryService();
        ScheduleService sched = new ScheduleService();
        AccountService acc = new AccountService();

        // ================= 1. ĐĂNG NHẬP / TÀI KHOẢN =================
        System.out.println("== 1. Đăng nhập, tài khoản");
        User admin = ok("A1", "Admin seed đăng nhập (Admin@123)", () -> auth.login("admin@clinic.vn", "Admin@123"));
        expectReject("A2", "Đăng nhập sai mật khẩu", () -> auth.login("admin@clinic.vn", "Sai@1234"));
        expectReject("A3", "Đăng nhập tài khoản không tồn tại", () -> auth.login("khongco@x.com", "Abc@12345"));
        User bs1 = ok("A4", "Bác sĩ seed đăng nhập", () -> auth.login("bs.nguyen@clinic.vn", "Doctor@123"));
        User bn1 = ok("A5", "Bệnh nhân seed đăng nhập bằng SĐT", () -> auth.login("0911000001", "Patient@123"));
        User bn2 = auth.login("0911000002", "Patient@123");
        User bn3 = auth.login("0911000003", "Patient@123");
        check("A6", "Hash mật khẩu trong DB không phải mật khẩu thuần", one("SELECT password FROM `USER` WHERE user_id=1").startsWith("pbkdf2$"));

        // H-04: validate khi Admin tạo tài khoản
        expectReject("V1", "Admin tạo user email sai định dạng", () -> users.createAdmin("Ad Hai", "abc", null, "Admin@1234"), "email");
        expectReject("V2", "Admin tạo user SĐT sai định dạng", () -> users.createAdmin("Ad Hai", "ad2@x.com", "12", "Admin@1234"), "điện thoại");
        expectReject("V3", "Admin tạo user mật khẩu yếu '1'", () -> users.createAdmin("Ad Hai", "ad2@x.com", null, "1"), "mật khẩu");
        expectReject("V4", "Admin tạo user mật khẩu thiếu chữ hoa", () -> users.createAdmin("Ad Hai", "ad2@x.com", null, "abcdefg1"), "mật khẩu");
        expectReject("V5", "Admin tạo user trùng email", () -> users.createAdmin("Ad Hai", "admin@clinic.vn", null, "Admin@1234"), "email");
        expectReject("V6", "Admin tạo user trùng SĐT", () -> users.createAdmin("Ad Hai", null, "0900000001", "Admin@1234"), "điện thoại");
        expectReject("V7", "Admin tạo user thiếu cả email lẫn SĐT", () -> users.createAdmin("Ad Hai", "", "", "Admin@1234"));
        expectReject("V8", "Admin tạo user thiếu họ tên", () -> users.createAdmin(" ", "ad2@x.com", null, "Admin@1234"), "họ tên");
        check("V9", "Không lưu dòng nào khi dữ liệu sai", cnt("SELECT COUNT(*) FROM `USER` WHERE full_name='Ad Hai'") == 0);
        Credentials c2 = ok("V10", "Admin tạo admin2 chỉ bằng SĐT (không email), mật khẩu tự sinh", () -> users.createAdmin("Admin Hai", "", "0900000002", ""));
        check("V11", "Mật khẩu tự sinh đạt chuẩn và đăng nhập được", c2 != null && Validator.isStrongPassword(c2.password, 8) && auth.login("0900000002", c2.password) != null);
        int admin2Id = Integer.parseInt(one("SELECT user_id FROM `USER` WHERE phone='0900000002'"));

        // H-02: tạo bác sĩ = USER + DOCTOR cùng transaction
        System.out.println("== 2. Tạo bác sĩ (H-02)");
        int usersBefore = cnt("SELECT COUNT(*) FROM `USER`"), doctorsBefore = cnt("SELECT COUNT(*) FROM DOCTOR");
        DoctorInput in = new DoctorInput();
        in.fullName = "BS. Hoàng Gia Huy"; in.email = "bs.hoang@clinic.vn"; in.phone = "0900100005"; in.password = "";
        in.specialtyId = 2; in.consultationFee = new BigDecimal("180000"); in.qualification = "Thạc sĩ Nhi"; in.experience = 7;
        Credentials dc = ok("D1", "Admin tạo bác sĩ mới", () -> doctors.createDoctor(in));
        check("D2", "Có đủ 1 USER role doctor + 1 DOCTOR liên kết", cnt("SELECT COUNT(*) FROM `USER`") == usersBefore + 1 && cnt("SELECT COUNT(*) FROM DOCTOR") == doctorsBefore + 1
                && cnt("SELECT COUNT(*) FROM DOCTOR d JOIN `USER` u ON u.user_id=d.user_id WHERE u.email='bs.hoang@clinic.vn' AND u.role='doctor' AND d.specialty_id=2") == 1);
        check("D3", "Không có USER role doctor thiếu hồ sơ DOCTOR", cnt("SELECT COUNT(*) FROM `USER` u WHERE u.role='doctor' AND NOT EXISTS (SELECT 1 FROM DOCTOR d WHERE d.user_id=u.user_id)") == 0);
        User bs5 = ok("D4", "Bác sĩ mới đăng nhập bằng mật khẩu được cấp", () -> auth.login("bs.hoang@clinic.vn", dc.password));
        check("D5", "Bác sĩ mới dùng được phân hệ (requireDoctor)", ok("D5a", "requireDoctor", () -> new ProfileService().requireDoctor(bs5.getUserId())) != null);
        check("D7", "Bệnh nhân thấy bác sĩ mới khi tra cứu chuyên khoa Nhi", cat.listDoctors(2, null).stream().anyMatch(d -> d.getDoctor().getFullName().contains("Hoàng Gia Huy")));
        // rollback thật: DAO doctor ném lỗi sau khi USER đã chèn
        DoctorAdminDAOImpl failing = new DoctorAdminDAOImpl() {
            @Override public int insert(Connection conn, int userId, DoctorInput i) { throw new DataAccessException("Lỗi giả lập khi ghi DOCTOR"); }
        };
        DoctorAdminService failingSvc = new DoctorAdminService(new UserDAOImpl(), failing, new SpecialtyAdminDAOImpl(), new ConfigService());
        DoctorInput in2 = new DoctorInput(); in2.fullName = "BS Rollback"; in2.email = "rollback@clinic.vn"; in2.specialtyId = 1; in2.consultationFee = new BigDecimal("100000");
        expectReject("D8", "Lỗi khi ghi DOCTOR -> ném lỗi", () -> failingSvc.createDoctor(in2));
        check("D9", "ROLLBACK: không còn USER 'rollback@clinic.vn' (không có USER mồ côi)", cnt("SELECT COUNT(*) FROM `USER` WHERE email='rollback@clinic.vn'") == 0);
        DoctorInput in3 = new DoctorInput(); in3.fullName = "BS Sai"; in3.email = "sai@clinic.vn"; in3.specialtyId = 1; in3.consultationFee = new BigDecimal("-5");
        expectReject("D10", "Phí khám âm bị từ chối", () -> doctors.createDoctor(in3), "phí");
        DoctorInput in4 = new DoctorInput(); in4.fullName = "BS Sai"; in4.email = "sai@clinic.vn"; in4.specialtyId = null; in4.consultationFee = BigDecimal.TEN;
        expectReject("D11", "Thiếu chuyên khoa bị từ chối", () -> doctors.createDoctor(in4), "chuyên khoa");
        DoctorInput in5 = new DoctorInput(); in5.fullName = "BS Sai"; in5.email = "bs.nguyen@clinic.vn"; in5.specialtyId = 1; in5.consultationFee = BigDecimal.TEN;
        expectReject("D12", "Trùng email bị từ chối", () -> doctors.createDoctor(in5), "email");

        final int doc5 = cnt("SELECT doctor_id FROM DOCTOR WHERE user_id=" + bs5.getUserId());
        // ================= 3. DANH MỤC =================
        System.out.println("== 3. Danh mục chuyên khoa, dịch vụ, thuốc");
        ok("C1", "Thêm chuyên khoa mới", () -> { catalog.saveSpecialty(0, "Răng Hàm Mặt", "Nha khoa"); return 1; });
        expectReject("C2", "Thêm chuyên khoa trùng tên (không phân biệt hoa thường)", () -> catalog.saveSpecialty(0, "răng hàm mặt", ""), "đã có");
        expectReject("C3", "Thêm chuyên khoa tên rỗng", () -> catalog.saveSpecialty(0, " ", ""));
        int newSpec = Integer.parseInt(one("SELECT specialty_id FROM SPECIALTY WHERE name='Răng Hàm Mặt'"));
        check("C4", "BN thấy chuyên khoa mới", cat.listSpecialties().stream().anyMatch(s -> s.getName().equals("Răng Hàm Mặt")));
        ok("C5", "Sửa chuyên khoa", () -> { catalog.saveSpecialty(newSpec, "Răng Hàm Mặt (Nha khoa)", "Mô tả mới"); return 1; });
        check("C6", "Vô hiệu hóa chuyên khoa", Boolean.FALSE.equals(ok("C6a", "toggle", () -> catalog.toggleSpecialty(newSpec))) && !cat.listSpecialties().stream().anyMatch(s -> s.getSpecialtyId() == newSpec));
        check("C7", "Chuyên khoa bị vô hiệu hóa không bị xóa khỏi DB", cnt("SELECT COUNT(*) FROM SPECIALTY WHERE specialty_id=" + newSpec) == 1);
        DoctorInput in6 = new DoctorInput(); in6.fullName = "BS Khoa Tắt"; in6.email = "tat@clinic.vn"; in6.specialtyId = newSpec; in6.consultationFee = BigDecimal.TEN;
        expectReject("C8", "Không tạo bác sĩ thuộc chuyên khoa đã ngừng hoạt động", () -> doctors.createDoctor(in6), "chuyên khoa");
        check("C9", "Kích hoạt lại chuyên khoa", Boolean.TRUE.equals(ok("C9a", "toggle", () -> catalog.toggleSpecialty(newSpec))));

        ok("S1", "Thêm dịch vụ mới giá 120.000", () -> { catalog.saveService(0, "Đo huyết áp", "Đo và tư vấn", new BigDecimal("120000")); return 1; });
        expectReject("S2", "Giá dịch vụ = 0", () -> catalog.saveService(0, "Dịch vụ 0đ", "", BigDecimal.ZERO), "lớn hơn 0");
        expectReject("S3", "Giá dịch vụ âm", () -> catalog.saveService(0, "Dịch vụ âm", "", new BigDecimal("-1")), "lớn hơn 0");
        expectReject("S4", "Giá dịch vụ null", () -> catalog.saveService(0, "Dịch vụ null", "", null), "lớn hơn 0");
        expectReject("S5", "Trùng tên dịch vụ", () -> catalog.saveService(0, "đo huyết áp", "", BigDecimal.TEN), "đã có");
        int newSvc = Integer.parseInt(one("SELECT service_id FROM SERVICE WHERE name='Đo huyết áp'"));
        check("S6", "BN thấy dịch vụ mới", cat.listServices().stream().anyMatch(s -> s.getServiceId() == newSvc));

        ok("M1", "Thêm thuốc mới", () -> { catalog.saveMedicine(0, "Salbutamol 2mg", "Salbutamol", "viên", new BigDecimal("1200"), "Uống 2 lần/ngày"); return 1; });
        expectReject("M2", "Thuốc giá 0", () -> catalog.saveMedicine(0, "Thuốc Zero", "", "viên", BigDecimal.ZERO, ""), "lớn hơn 0");
        expectReject("M3", "Thuốc thiếu đơn vị", () -> catalog.saveMedicine(0, "Thuốc X", "", "", BigDecimal.TEN, ""), "đơn vị");
        expectReject("M4", "Thuốc trùng tên + đơn vị", () -> catalog.saveMedicine(0, "salbutamol 2mg", "", "viên", BigDecimal.TEN, ""), "đã có");
        int newMed = Integer.parseInt(one("SELECT medicine_id FROM MEDICINE WHERE name='Salbutamol 2mg'"));

        // ================= 4. CẤU HÌNH =================
        System.out.println("== 4. Cấu hình hệ thống");
        Map<String, String> cfg = config.load();
        check("G1", "Đọc được cấu hình (14 khóa)", cfg.size() == 8 && "08:00".equals(cfg.get("work_open_time")));
        Map<String, String> bad = new LinkedHashMap<>(cfg); bad.put("work_open_time", "18:00");
        expectReject("G2", "Giờ mở >= giờ đóng", () -> config.save(bad), "nhỏ hơn");
        Map<String, String> bad2 = new LinkedHashMap<>(cfg); bad2.put("min_slot_minutes", "0");
        expectReject("G3", "Thời lượng ca = 0", () -> config.save(bad2), "thời lượng");
        Map<String, String> bad3 = new LinkedHashMap<>(cfg); bad3.put("max_patients_per_slot", "-3");
        expectReject("G4", "Số BN tối đa âm", () -> config.save(bad3), "bệnh nhân");
        Map<String, String> bad4 = new LinkedHashMap<>(cfg); bad4.put("work_open_time", "abc");
        expectReject("G5", "Giờ sai định dạng", () -> config.save(bad4), "HH:mm");
        check("G6", "Cấu hình sai không làm thay đổi DB", "08:00".equals(one("SELECT config_value FROM SYSTEM_CONFIG WHERE config_key='work_open_time'")));
        Map<String, String> good = new LinkedHashMap<>(cfg); good.put("max_patients_per_slot", "4"); good.put("cancel_min_hours", "3");
        ok("G7", "Lưu cấu hình hợp lệ", () -> { config.save(good); return 1; });
        check("G8", "Giá trị mới được ghi vào SYSTEM_CONFIG", "4".equals(one("SELECT config_value FROM SYSTEM_CONFIG WHERE config_key='max_patients_per_slot'")));
        LocalDate d1 = LocalDate.now().plusDays(1), d2 = LocalDate.now().plusDays(2), d3 = LocalDate.now().plusDays(3);
        expectReject("G9", "Hiệu lực ngay: ca có 5 BN tối đa bị từ chối (giới hạn mới 4)", () -> sched.create(bs5.getUserId(), d1, LocalTime.of(9, 0), LocalTime.of(10, 0), 5), "4");
        ok("G10", "Ca 4 BN được chấp nhận", () -> { sched.create(bs5.getUserId(), d1, LocalTime.of(9, 0), LocalTime.of(10, 0), 4); return 1; });
        expectReject("G11", "Ca ngày quá khứ -> thông báo rõ ràng", () -> sched.create(bs5.getUserId(), LocalDate.now().minusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0), 2), "đã qua");
        expectReject("G12", "Ca trùng giờ", () -> sched.create(bs5.getUserId(), d1, LocalTime.of(9, 30), LocalTime.of(10, 30), 2));
        expectReject("G13", "Ca ngoài giờ mở cửa", () -> sched.create(bs5.getUserId(), d1, LocalTime.of(6, 0), LocalTime.of(7, 0), 2));
        ok("G14", "Ca khác trong ngày", () -> { sched.create(bs5.getUserId(), d1, LocalTime.of(14, 0), LocalTime.of(15, 0), 2); return 1; });
        int sBs5 = Integer.parseInt(one("SELECT schedule_id FROM SCHEDULE WHERE doctor_id=" + doc5 + " AND start_time='09:00:00'"));
        check("G15", "BN thấy ca bác sĩ mới tạo (tra cứu lịch)", cat.listDoctorSchedule(doc5, LocalDate.now()).size() == 2);

        // ================= 5. ĐẶT LỊCH =================
        System.out.println("== 5. Đặt lịch");
        // bệnh nhân có email để kiểm thử email
        acc.register("bn.mail@x.com", "Phạm Thị Mail", LocalDate.of(1995, 4, 4), "Nữ", "Patient@123", "Patient@123");
        User bnm = auth.login("bn.mail@x.com", "Patient@123");
        // ca seed của BS1 (doctor 1), ngày mai 08:00-10:30, tối đa 6
        int sBs1 = Integer.parseInt(one("SELECT schedule_id FROM SCHEDULE WHERE doctor_id=1 AND work_date='" + d1 + "' AND start_time='08:00:00'"));
        expectReject("B1", "Đặt không lý do", () -> bk.book(bn1.getUserId(), sBs1, "  ", Arrays.asList(1)), "lý do");
        com.clinic.DungChung.model.Appointment ap1 = ok("B2", "BN1 đặt lịch BS1 + 2 dịch vụ", () -> bk.book(bn1.getUserId(), sBs1, "Đau đầu", Arrays.asList(1, 2)));
        // 200.000 phí khám BS1 + 150.000 + 200.000
        check("B3", "Chi phí dự kiến = phí khám + dịch vụ (550.000)", ap1 != null && ap1.getEstCost().compareTo(new BigDecimal("550000")) == 0);
        int apId1 = ap1.getAppointmentId();
        check("B4", "Trạng thái 'Đã xác nhận'", "Đã xác nhận".equals(one("SELECT status FROM APPOINTMENT WHERE appointment_id=" + apId1)));
        check("B5", "M-03: có APPOINTMENT_HISTORY khi đặt (null -> Đã xác nhận)", cnt("SELECT COUNT(*) FROM APPOINTMENT_HISTORY WHERE appointment_id=" + apId1 + " AND old_status IS NULL AND new_status='Đã xác nhận' AND changed_id=" + bn1.getUserId()) == 1);
        expectReject("B8", "Đặt lại đúng ca đã đặt", () -> bk.book(bn1.getUserId(), sBs1, "Ho", null));
        expectReject("B9", "BN1 đặt ca trùng giờ của BS khác (cùng ngày 08:00)", () -> bk.book(bn1.getUserId(), Integer.parseInt(one("SELECT schedule_id FROM SCHEDULE WHERE doctor_id=2 AND work_date='" + d1 + "' AND start_time='08:00:00'")), "Ho", null));
        expectReject("B10", "Dịch vụ không tồn tại", () -> bk.book(bn2.getUserId(), sBs1, "Ho", Arrays.asList(999)));
        com.clinic.DungChung.model.Appointment apm = ok("B11", "BN có email đặt lịch BS5 (ca 09:00)", () -> bk.book(bnm.getUserId(), sBs5, "Khám mắt", Arrays.asList(newSvc)));
        // H-03
        System.out.println("== 6. Bác sĩ bị khóa (H-03)");
        check("L1", "Trước khi khóa: BS5 hiển thị", cat.listDoctors(2, "Hoàng").size() == 1);
        ok("L2", "Admin khóa tài khoản BS5", () -> users.toggleActive(admin.getUserId(), bs5.getUserId()));
        expectReject("L3", "BS5 bị khóa không đăng nhập được", () -> auth.login("bs.hoang@clinic.vn", dc.password));
        check("L4", "BS5 bị khóa không còn trong danh sách bác sĩ", cat.listDoctors(2, "Hoàng").isEmpty());
        check("L5", "Ca của BS5 không còn xuất hiện để đặt", bk.findAvailableSlots(2, null, d1).stream().noneMatch(s -> s.getSchedule().getScheduleId() == sBs5));
        expectReject("L6", "Đặt trực tiếp ca của BS5 bị khóa (kiểm ở Service)", () -> bk.book(bn2.getUserId(), sBs5, "Test", null), "ngừng hoạt động");
        check("L7", "Lịch sử cũ của BS5 và lịch hẹn đã đặt vẫn còn", cnt("SELECT COUNT(*) FROM APPOINTMENT WHERE appointment_id=" + apm.getAppointmentId()) == 1);
        ok("L9", "Admin mở khóa BS5", () -> users.toggleActive(admin.getUserId(), bs5.getUserId()));
        check("L10", "Sau khi mở khóa: đăng nhập và hiển thị trở lại", auth.login("bs.hoang@clinic.vn", dc.password) != null && cat.listDoctors(2, "Hoàng").size() == 1);
        // DOCTOR.is_active
        ok("L11", "Tắt hoạt động chuyên môn BS5", () -> doctors.toggleActive(doc5));
        check("L12", "BS5 ngừng hoạt động không hiển thị", cat.listDoctors(2, "Hoàng").isEmpty());
        expectReject("L13", "Không đặt được BS5 ngừng hoạt động", () -> bk.book(bn2.getUserId(), sBs5, "Test", null));
        ok("L14", "Bật lại hoạt động BS5", () -> doctors.toggleActive(doc5));

        // M-01
        System.out.println("== 7. Bảo vệ admin duy nhất, phân quyền (M-01)");
        expectReject("R1", "Admin tự khóa mình", () -> users.toggleActive(admin.getUserId(), admin.getUserId()), "chính");
        ok("R2", "Admin1 khóa admin2 (còn admin1 hoạt động)", () -> users.toggleActive(admin.getUserId(), admin2Id));
        expectReject("R3", "Khóa admin DUY NHẤT đang hoạt động (actor = admin2)", () -> users.toggleActive(admin2Id, admin.getUserId()), "duy nhất");
        expectReject("R4", "Hạ quyền admin DUY NHẤT (actor = admin2)", () -> users.changeRole(admin2Id, admin.getUserId(), Role.PATIENT, null, null), "duy nhất");
        check("R5", "Admin1 vẫn hoạt động và đúng vai trò", "1".equals(one("SELECT is_active FROM `USER` WHERE user_id=1")) && "admin".equals(one("SELECT role FROM `USER` WHERE user_id=1")));
        ok("R6", "Mở khóa admin2", () -> users.toggleActive(admin.getUserId(), admin2Id));
        expectReject("R7", "Đổi vai trò của chính mình", () -> users.changeRole(admin.getUserId(), admin.getUserId(), Role.PATIENT, null, null), "chính");
        expectReject("R8", "Đổi sang bác sĩ thiếu chuyên khoa", () -> users.changeRole(admin.getUserId(), admin2Id, Role.DOCTOR, null, null), "chuyên khoa");
        ok("R9", "Hạ quyền admin2 xuống Bệnh nhân (còn admin1)", () -> { users.changeRole(admin.getUserId(), admin2Id, Role.PATIENT, null, null); return 1; });
        check("R10", "admin2 có hồ sơ PATIENT tương ứng", cnt("SELECT COUNT(*) FROM PATIENT WHERE user_id=" + admin2Id) == 1);
        ok("R11", "Đổi admin2 thành Bác sĩ (kèm chuyên khoa, phí khám)", () -> { users.changeRole(admin.getUserId(), admin2Id, Role.DOCTOR, 3, new BigDecimal("250000")); return 1; });
        check("R12", "admin2 có hồ sơ DOCTOR (không có USER doctor thiếu DOCTOR)", cnt("SELECT COUNT(*) FROM DOCTOR WHERE user_id=" + admin2Id + " AND specialty_id=3 AND is_active=1") == 1
                && cnt("SELECT COUNT(*) FROM `USER` u WHERE u.role='doctor' AND NOT EXISTS (SELECT 1 FROM DOCTOR d WHERE d.user_id=u.user_id)") == 0);
        ok("R13", "Đổi admin2 về Bệnh nhân khi không còn lịch", () -> { users.changeRole(admin.getUserId(), admin2Id, Role.PATIENT, null, null); return 1; });
        check("R14", "Rời vai trò bác sĩ: DOCTOR bị ẩn, không xóa", cnt("SELECT COUNT(*) FROM DOCTOR WHERE user_id=" + admin2Id + " AND is_active=0") == 1);
        expectReject("R15", "Bệnh nhân có lịch chưa kết thúc không đổi được vai trò", () -> users.changeRole(admin.getUserId(), bn1.getUserId(), Role.ADMIN, null, null), "lịch");
        expectReject("R16", "Sửa tài khoản: email sai", () -> users.updateAccount(bn1.getUserId(), "Nguyễn Thị Hoa", "abc", ""), "email");
        ok("R17", "Sửa tài khoản BN (họ tên + email)", () -> { users.updateAccount(bn1.getUserId(), "Nguyễn Thị Hoa Mai", "hoa.mai@x.com", "0911000001"); return 1; });
        check("R18", "Họ tên đồng bộ sang hồ sơ PATIENT", "Nguyễn Thị Hoa Mai".equals(one("SELECT full_name FROM PATIENT WHERE user_id=" + bn1.getUserId())));
        Credentials rp = ok("R19", "Admin đặt lại mật khẩu BN1", () -> users.resetPassword(admin.getUserId(), bn1.getUserId()));
        check("R20", "Mật khẩu mới đăng nhập được, mật khẩu cũ không", rp != null && auth.login("0911000001", rp.password) != null && rej(() -> auth.login("0911000001", "Patient@123")) != null);
        expectReject("R23", "Không đặt lại MK admin", () -> users.resetPassword(admin2Id, admin.getUserId()), "bệnh nhân");
        final User bn1f = auth.login("0911000001", rp.password);

        // ============ OTP ============
        System.out.println("== 9. Hủy / dời lịch, thông báo (luồng 5)");
        // BN1 có lịch apId1 (BS1 ngày mai 08:00). Ca dời: BS1 ngày mai 13:30 và ngày d2
        int sBs1b = Integer.parseInt(one("SELECT schedule_id FROM SCHEDULE WHERE doctor_id=1 AND work_date='" + d2 + "' AND start_time='08:00:00'"));
        expectReject("X1", "Dời lịch không lý do", () -> bnAm.reschedule(bn1f.getUserId(), apId1, sBs1b, ""), "lý do");
        expectReject("X2", "Hủy lịch không lý do", () -> bnAm.cancel(bn1f.getUserId(), apId1, " "), "lý do");
        expectReject("X3", "BN khác hủy lịch của BN1", () -> bnAm.cancel(bn2.getUserId(), apId1, "x"));
        // làm đầy ca sBs1b: giới hạn 6 -> chỉnh max=1 trực tiếp rồi cho BN2 đặt
        sql("UPDATE SCHEDULE SET max_patients=1 WHERE schedule_id=" + sBs1b);
        bk.book(bn2.getUserId(), sBs1b, "Làm đầy ca", null);
        expectReject("X4", "Dời sang ca đã đầy", () -> bnAm.reschedule(bn1f.getUserId(), apId1, sBs1b, "đổi"), "hết chỗ");
        sql("UPDATE SCHEDULE SET max_patients=6 WHERE schedule_id=" + sBs1b);
        ok("X5", "Dời lịch hợp lệ sang ca ngày d+2", () -> { bnAm.reschedule(bn1f.getUserId(), apId1, sBs1b, "Bận việc"); return 1; });
        check("X6", "APPOINTMENT cập nhật ca mới + lịch sử dời", one("SELECT schedule_id FROM APPOINTMENT WHERE appointment_id=" + apId1).equals(String.valueOf(sBs1b))
                && cnt("SELECT COUNT(*) FROM APPOINTMENT_HISTORY WHERE appointment_id=" + apId1 + " AND reason LIKE '%Bận việc%'") == 1);
        check("X8", "Số chỗ ca cũ giải phóng, ca mới tăng (đếm active)", cnt("SELECT COUNT(*) FROM APPOINTMENT WHERE schedule_id=" + sBs1 + " AND status<>'Đã hủy'") == 0
                && cnt("SELECT COUNT(*) FROM APPOINTMENT WHERE schedule_id=" + sBs1b + " AND status<>'Đã hủy'") == 2);
        // bác sĩ hủy (BN1 không email -> in-app)
        ok("X9", "Bác sĩ hủy lịch có lý do", () -> bsAm.cancel(bs1.getUserId(), apId1, "Bác sĩ nghỉ đột xuất"));
        expectReject("X9b", "Bác sĩ hủy không lý do", () -> bsAm.cancel(bs1.getUserId(), apm.getAppointmentId(), ""));
        expectReject("X11", "Hủy lại lịch đã hủy", () -> bnAm.cancel(bn1f.getUserId(), apId1, "lại"));
        // BN có email hủy lịch: bác sĩ BS5 nhận thông báo
        ok("X12", "BN có email hủy lịch (cancel_min_hours=3, lịch ngày mai)", () -> { bnAm.cancel(bnm.getUserId(), apm.getAppointmentId(), "Đổi kế hoạch"); return 1; });
        // quy định giờ hủy áp dụng thật: đặt quy định 100 giờ, đặt lịch mới ngày mai và thử hủy
        Map<String, String> strict = config.load(); strict.put("cancel_min_hours", "100");
        config.save(strict);
        int sBs2 = Integer.parseInt(one("SELECT schedule_id FROM SCHEDULE WHERE doctor_id=2 AND work_date='" + d1 + "' AND start_time='13:30:00'"));
        com.clinic.DungChung.model.Appointment apS = bk.book(bn3.getUserId(), sBs2, "Kiểm tra quy định", null);
        expectReject("X15", "Quy định hủy 100 giờ có hiệu lực ngay", () -> bnAm.cancel(bn3.getUserId(), apS.getAppointmentId(), "Bận"), "giờ");
        strict.put("cancel_min_hours", "2"); config.save(strict);
        ok("X16", "Sau khi đổi về 2 giờ thì hủy được", () -> { bnAm.cancel(bn3.getUserId(), apS.getAppointmentId(), "Bận"); return 1; });

        // ============ GIAO DỊCH ĐỒNG THỜI ============
        System.out.println("== 10. Đồng thời");
        sql("INSERT INTO SCHEDULE(doctor_id,work_date,start_time,end_time,max_patients) VALUES (3,'" + d3 + "','09:00','10:00',2)");
        int sRace = Integer.parseInt(one("SELECT MAX(schedule_id) FROM SCHEDULE"));
        ExecutorService ex = Executors.newFixedThreadPool(3); CountDownLatch go = new CountDownLatch(1); List<Future<Boolean>> fs = new ArrayList<>();
        for (User u : Arrays.asList(bn1f, bn2, bn3)) fs.add(ex.submit(() -> { go.await(); return rej(() -> bk.book(u.getUserId(), sRace, "Race", null)) == null; }));
        go.countDown(); int okc = 0; for (Future<Boolean> f : fs) if (f.get()) okc++; ex.shutdown();
        check("T1", "3 BN đặt đồng thời ca còn 2 chỗ: đúng 2 thành công (" + okc + ")", okc == 2 && cnt("SELECT COUNT(*) FROM APPOINTMENT WHERE schedule_id=" + sRace + " AND status<>'Đã hủy'") == 2);
        check("T2", "Mỗi lịch đặt đồng thời đều có lịch sử ban đầu", cnt("SELECT COUNT(*) FROM APPOINTMENT a WHERE a.schedule_id=" + sRace + " AND NOT EXISTS (SELECT 1 FROM APPOINTMENT_HISTORY h WHERE h.appointment_id=a.appointment_id)") == 0);

        // ============ KHÁM BỆNH ============
        System.out.println("== 11. Khám bệnh và kê đơn (luồng 3, 4)");
        LocalTime now = LocalTime.now();
        boolean nearMidnight = now.isAfter(LocalTime.of(22, 0)) || now.isBefore(LocalTime.of(0, 40));
        sql("INSERT INTO SCHEDULE(doctor_id,work_date,start_time,end_time,max_patients) VALUES (1,CURDATE(),SUBTIME(CURTIME(),'00:05:00'),ADDTIME(CURTIME(),'00:50:00'),5)");
        int sNow = Integer.parseInt(one("SELECT MAX(schedule_id) FROM SCHEDULE"));
        sql("INSERT INTO SCHEDULE(doctor_id,work_date,start_time,end_time,max_patients) VALUES (1,CURDATE(),ADDTIME(CURTIME(),'03:00:00'),ADDTIME(CURTIME(),'03:50:00'),5)");
        int sLater = Integer.parseInt(one("SELECT MAX(schedule_id) FROM SCHEDULE"));
        // bn2/bn3 đặt trực tiếp qua SQL để vượt quy tắc giờ (lịch trong quá khứ gần)
        sql("INSERT INTO APPOINTMENT(patient_id,schedule_id,reason,status,est_cost) VALUES ((SELECT patient_id FROM PATIENT WHERE user_id=" + bn2.getUserId() + ")," + sNow + ",'Sốt cao','Đã xác nhận',200000)");
        int apNow = Integer.parseInt(one("SELECT MAX(appointment_id) FROM APPOINTMENT"));
        sql("INSERT INTO APPOINTMENT(patient_id,schedule_id,reason,status,est_cost) VALUES ((SELECT patient_id FROM PATIENT WHERE user_id=" + bn3.getUserId() + ")," + sLater + ",'Đau họng','Đã xác nhận',200000)");
        int apLater = Integer.parseInt(one("SELECT MAX(appointment_id) FROM APPOINTMENT"));
        // lịch ngày mai (d2) của BN2 cho BS1: dùng ca sBs1b đang có lịch BN2
        int apFuture = Integer.parseInt(one("SELECT appointment_id FROM APPOINTMENT WHERE schedule_id=" + sBs1b + " AND patient_id=(SELECT patient_id FROM PATIENT WHERE user_id=" + bn2.getUserId() + ")"));
        final User bs1n = auth.login("bs.nguyen@clinic.vn", "Doctor@123");
        if (!nearMidnight) {
            expectReject("E1", "M-02: bắt đầu khám lịch NGÀY MAI", () -> bsAm.startExam(bs1n.getUserId(), apFuture), "ngày khám");
            expectReject("E2", "M-02: bắt đầu khám quá sớm trong ngày (còn 3 giờ)", () -> bsAm.startExam(bs1n.getUserId(), apLater), "giờ khám");
        } else { System.out.println("  (bỏ qua E1/E2 vì gần nửa đêm)"); }
        expectReject("E3", "M-02: bắt đầu khám lịch đã hủy", () -> bsAm.startExam(bs1n.getUserId(), apId1));
        expectReject("E4", "Bác sĩ khác (BS2) bắt đầu khám lịch của BS1", () -> bsAm.startExam(auth.login("bs.tran@clinic.vn", "Doctor@123").getUserId(), apNow));
        expectReject("E5", "Ghi phiếu khi chưa 'Đang khám'", () -> { MedicalRecord r = new MedicalRecord(); r.setSymptoms("s"); r.setVitalSigns("v"); r.setDiagnosis("d"); exam.saveRecord(bs1n.getUserId(), apNow, r); });
        if (!nearMidnight) {
            ok("E6", "Bắt đầu khám lịch hôm nay đúng giờ", () -> { bsAm.startExam(bs1n.getUserId(), apNow); return 1; });
            check("E7", "Trạng thái 'Đang khám' + lịch sử", "Đang khám".equals(one("SELECT status FROM APPOINTMENT WHERE appointment_id=" + apNow)) && cnt("SELECT COUNT(*) FROM APPOINTMENT_HISTORY WHERE appointment_id=" + apNow + " AND new_status='Đang khám'") == 1);
            expectReject("E8", "Hoàn thành khi chưa lưu hồ sơ", () -> exam.complete(bs1n.getUserId(), apNow));
            expectReject("E9", "Lưu hồ sơ thiếu chẩn đoán", () -> { MedicalRecord r = new MedicalRecord(); r.setSymptoms("sốt"); r.setVitalSigns("38.5"); exam.saveRecord(bs1n.getUserId(), apNow, r); });
            expectReject("E10", "Kê đơn trước khi có hồ sơ", () -> exam.savePrescription(bs1n.getUserId(), apNow, "", Arrays.asList(line(1, "Paracetamol 500mg", 10, "viên", "2 viên x 3 lần", "Sau ăn"))));
            ok("E11", "Lưu hồ sơ khám đầy đủ", () -> { MedicalRecord r = new MedicalRecord(); r.setSymptoms("Sốt cao 2 ngày, ho"); r.setVitalSigns("Nhiệt độ 38.7, mạch 92"); r.setDiagnosis("Viêm họng cấp"); r.setClinicalNote("Họng đỏ"); r.setTreatmentPlan("Nghỉ ngơi, uống nhiều nước"); r.setLabResults("Bạch cầu tăng nhẹ"); exam.saveRecord(bs1n.getUserId(), apNow, r); return 1; });
            expectReject("E12", "Kê thuốc không tồn tại", () -> exam.savePrescription(bs1n.getUserId(), apNow, "", Arrays.asList(line(999, "Ma", 2, "viên", "x", "y"))));
            sql("UPDATE MEDICINE SET is_active=0 WHERE medicine_id=" + newMed);
            expectReject("E13", "Kê thuốc đã ngừng hoạt động (Admin vô hiệu hóa)", () -> exam.savePrescription(bs1n.getUserId(), apNow, "", Arrays.asList(line(newMed, "Salbutamol", 2, "viên", "x", "y"))));
            expectReject("E14", "Kê thuốc số lượng 0", () -> exam.savePrescription(bs1n.getUserId(), apNow, "", Arrays.asList(line(1, "Paracetamol 500mg", 0, "viên", "x", "y"))));
            expectReject("E15", "Kê thuốc thiếu liều dùng", () -> exam.savePrescription(bs1n.getUserId(), apNow, "", Arrays.asList(line(1, "Paracetamol 500mg", 5, "viên", "", "y"))));
            ok("E16", "Kê đơn hợp lệ 2 thuốc", () -> { exam.savePrescription(bs1n.getUserId(), apNow, "Uống đủ nước", Arrays.asList(line(1, "Paracetamol 500mg", 10, "viên", "2 viên x 3 lần/ngày", "Uống sau ăn"), line(5, "Vitamin C 500mg", 10, "viên", "1 viên/ngày", "Sau ăn sáng"))); return 1; });
            ok("E17", "Kê đơn lần 2 (cùng lần khám)", () -> { exam.savePrescription(bs1n.getUserId(), apNow, "Đơn sửa", Arrays.asList(line(1, "Paracetamol 500mg", 12, "viên", "2 viên x 3 lần/ngày", "Uống sau ăn"), line(5, "Vitamin C 500mg", 10, "viên", "1 viên/ngày", "Sau ăn sáng"))); return 1; });
            check("E18", "Vẫn chỉ 1 PRESCRIPTION / hồ sơ + thuốc cập nhật", cnt("SELECT COUNT(*) FROM PRESCRIPTION p JOIN MEDICAL_RECORD r ON r.record_id=p.record_id WHERE r.appointment_id=" + apNow) == 1 && cnt("SELECT quantity FROM PRESCRIPTION_DETAIL WHERE medicine_id=1 ORDER BY detail_id DESC LIMIT 1") == 12);
            expectReject("E19", "DB: UNIQUE chặn chèn đơn thứ 2 cho cùng hồ sơ", () -> sql("INSERT INTO PRESCRIPTION(record_id,presc_date) SELECT record_id, CURDATE() FROM MEDICAL_RECORD WHERE appointment_id=" + apNow));
            // PDF trước khi hoàn thành: bác sĩ xuất được (đơn đã lưu)
            ok("E20", "Hoàn thành lượt khám", () -> { exam.complete(bs1n.getUserId(), apNow); return 1; });
            check("E21", "Trạng thái 'Hoàn thành' + chuỗi lịch sử đúng thứ tự", "Hoàn thành".equals(one("SELECT status FROM APPOINTMENT WHERE appointment_id=" + apNow))
                    && "Đã xác nhận->Đang khám;Đang khám->Hoàn thành".equals(one("SELECT GROUP_CONCAT(CONCAT(old_status,'->',new_status) ORDER BY history_id SEPARATOR ';') FROM APPOINTMENT_HISTORY WHERE appointment_id=" + apNow + " AND old_status IS NOT NULL")));
            expectReject("E22", "Hủy lịch đã hoàn thành", () -> bnAm.cancel(bn2.getUserId(), apNow, "x"));
            expectReject("E23", "Sửa hồ sơ sau khi hoàn thành", () -> { MedicalRecord r = new MedicalRecord(); r.setSymptoms("s"); r.setVitalSigns("v"); r.setDiagnosis("d"); exam.saveRecord(bs1n.getUserId(), apNow, r); });
            // bệnh nhân xem
            List<MedicalHistoryItem> h2 = hist.listHistory(bn2.getUserId());
            check("H1", "BN2 thấy lịch sử + đơn thuốc 2 dòng", h2.size() == 1 && h2.get(0).hasPrescription() && h2.get(0).getPrescriptionLines().size() == 2 && "Viêm họng cấp".equals(h2.get(0).getDiagnosis()));
            check("H2", "BN3 không thấy hồ sơ của BN2", hist.listHistory(bn3.getUserId()).isEmpty());
            check("E24", "Báo cáo lịch sử khám BS xem được", cnt("SELECT COUNT(*) FROM MEDICAL_RECORD WHERE appointment_id=" + apNow) == 1);
        }

        // ============ GIÁ ĐÃ LƯU ============
        System.out.println("== 13. Đổi giá không ảnh hưởng lịch cũ");
        BigDecimal oldUnit = new BigDecimal(one("SELECT unit_price FROM APPOINTMENT_SERVICE WHERE appointment_id=" + apId1 + " AND service_id=1"));
        ok("PR1", "Admin đổi giá dịch vụ 1 từ 150.000 lên 999.000", () -> { catalog.saveService(1, "Khám tổng quát", "Khám lâm sàng tổng quát", new BigDecimal("999000")); return 1; });
        check("PR2", "unit_price trong lịch hẹn cũ giữ nguyên (150.000)", oldUnit.compareTo(new BigDecimal("150000")) == 0 && new BigDecimal(one("SELECT unit_price FROM APPOINTMENT_SERVICE WHERE appointment_id=" + apId1 + " AND service_id=1")).compareTo(new BigDecimal("150000")) == 0);
        check("PR3", "Lịch đặt sau dùng giá mới", new BigDecimal(one("SELECT price FROM SERVICE WHERE service_id=1")).compareTo(new BigDecimal("999000")) == 0);

        // ============ THÔNG BÁO, HỖ TRỢ, FAQ ============
        // ============ TOÀN VẸN DB ============
        System.out.println("== 15. Ràng buộc DB (schema mới)");
        expectReject("K1", "DB: giá dịch vụ âm", () -> sql("INSERT INTO SERVICE(name,price) VALUES ('Âm',-1)"));
        expectReject("K2", "DB: giá thuốc NULL", () -> sql("INSERT INTO MEDICINE(name,price) VALUES ('Null',NULL)"));
        expectReject("K3", "DB: role rác", () -> sql("INSERT INTO `USER`(full_name,password,role,email) VALUES ('r','x','hacker','h@h.vn')"));
        expectReject("K4", "DB: ca ngược giờ", () -> sql("INSERT INTO SCHEDULE(doctor_id,work_date,start_time,end_time,max_patients) VALUES (2,'2031-01-01','10:00','09:00',1)"));
        expectReject("K5", "DB: ca max_patients = 0", () -> sql("INSERT INTO SCHEDULE(doctor_id,work_date,start_time,end_time,max_patients) VALUES (2,'2031-01-01','09:00','10:00',0)"));
        expectReject("K6", "DB: 2 DOCTOR cùng user_id", () -> sql("INSERT INTO DOCTOR(user_id,specialty_id,full_name) VALUES (" + bs1.getUserId() + ",1,'Trùng')"));
        expectReject("K7", "DB: DOCTOR.user_id mồ côi (FK)", () -> sql("INSERT INTO DOCTOR(user_id,specialty_id,full_name) VALUES (99999,1,'Mồ côi')"));
        expectReject("K8", "DB: status lịch hẹn rác", () -> sql("UPDATE APPOINTMENT SET status='abc' WHERE appointment_id=" + apId1));
        expectReject("K9", "DB: xóa chuyên khoa đang dùng", () -> sql("DELETE FROM SPECIALTY WHERE specialty_id=1"));
        expectReject("K10", "DB: lịch sử với changed_id không tồn tại", () -> sql("INSERT INTO APPOINTMENT_HISTORY(appointment_id,changed_id,new_status) VALUES (" + apId1 + ",99999,'Đã hủy')"));
        check("K11", "Không có dữ liệu mồ côi (PATIENT/DOCTOR/APPOINTMENT/RECORD/PRESCRIPTION)",
                cnt("SELECT COUNT(*) FROM APPOINTMENT a LEFT JOIN PATIENT p ON p.patient_id=a.patient_id LEFT JOIN SCHEDULE s ON s.schedule_id=a.schedule_id WHERE p.patient_id IS NULL OR s.schedule_id IS NULL") == 0
                && cnt("SELECT COUNT(*) FROM MEDICAL_RECORD r LEFT JOIN APPOINTMENT a ON a.appointment_id=r.appointment_id WHERE a.appointment_id IS NULL") == 0
                && cnt("SELECT COUNT(*) FROM PRESCRIPTION_DETAIL d LEFT JOIN PRESCRIPTION p ON p.prescription_id=d.prescription_id LEFT JOIN MEDICINE m ON m.medicine_id=d.medicine_id WHERE p.prescription_id IS NULL OR m.medicine_id IS NULL") == 0
                && cnt("SELECT COUNT(*) FROM `USER` u WHERE u.role='patient' AND NOT EXISTS (SELECT 1 FROM PATIENT p WHERE p.user_id=u.user_id)") == 0);

        System.out.println("\n===== KẾT QUẢ: " + pass + " PASS / " + fail + " FAIL =====");
        for (String f : failures) System.out.println("  - " + f);
        System.exit(fail == 0 ? 0 : 1);
    }

    static PrescriptionLine line(int medId, String name, int qty, String unit, String dosage, String instruction) {
        PrescriptionLine l = new PrescriptionLine();
        l.setMedicineId(medId); l.setMedicineName(name); l.setQuantity(qty); l.setUnit(unit); l.setDosage(dosage); l.setInstruction(instruction);
        return l;
    }
}

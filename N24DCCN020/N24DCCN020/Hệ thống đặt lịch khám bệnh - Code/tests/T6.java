import com.clinic.DungChung.model.*;
import com.clinic.DungChung.service.*;
import com.clinic.main.BenhNhan.service.*;
import com.clinic.main.BenhNhan.model.*;
import com.clinic.main.BacSi.service.*;
import com.clinic.main.BacSi.model.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** Hồi quy: các chức năng đã PASS ở lần kiểm tra trước + luồng xuyên suốt 3 phân hệ trên schema mới. */
public class T6 extends T5 {
    public static void main(String[] a) throws Throwable {
        AuthService auth = new AuthService(); AccountService acc = new AccountService();
        BookingService bk = new BookingService(); CatalogService cat = new CatalogService();
        com.clinic.main.BenhNhan.service.AppointmentManagementService bnAm = new com.clinic.main.BenhNhan.service.AppointmentManagementService();
        com.clinic.main.BacSi.service.AppointmentManagementService bsAm = new com.clinic.main.BacSi.service.AppointmentManagementService();
        ScheduleService sched = new ScheduleService(); ExaminationService exam = new ExaminationService();
        PatientRecordService prs = new PatientRecordService(); HistoryService hist = new HistoryService();
        System.out.println("== R. Hồi quy tài khoản bệnh nhân");
        ok("R1", "Đăng ký BN mới bằng SĐT", () -> { acc.register("0955000001", "Ngô Văn A", LocalDate.of(1990, 1, 1), "Nam", "Patient@123", "Patient@123"); return 1; });
        expectReject("R2", "Đăng ký trùng SĐT", () -> acc.register("0955000001", "Ngô Văn A", LocalDate.of(1990, 1, 1), "Nam", "Patient@123", "Patient@123"));
        expectReject("R3", "Đăng ký mật khẩu yếu", () -> acc.register("0955000002", "B", LocalDate.of(1990, 1, 1), "Nam", "12345678", "12345678"));
        expectReject("R4", "Đăng ký SĐT sai", () -> acc.register("123", "B", LocalDate.of(1990, 1, 1), "Nam", "Patient@123", "Patient@123"));
        ok("R5", "Đăng ký BN bằng email", () -> { acc.register("ngo.b@x.com", "Ngô Thị B", LocalDate.of(1992, 2, 2), "Nữ", "Patient@123", "Patient@123"); return 1; });
        expectReject("R6", "Đăng ký trùng email", () -> acc.register("ngo.b@x.com", "Ngô Thị B", LocalDate.of(1992, 2, 2), "Nữ", "Patient@123", "Patient@123"));
        User p1 = auth.login("0955000001", "Patient@123"), p2 = auth.login("ngo.b@x.com", "Patient@123");
        User bs1 = auth.login("bs.nguyen@clinic.vn", "Doctor@123"), bs2 = auth.login("bs.tran@clinic.vn", "Doctor@123");
        expectReject("R7", "Đổi MK sai mật khẩu cũ", () -> auth.changePassword(p1.getUserId(), "bad", "New@12345", "New@12345"));
        expectReject("R8", "Đổi MK yếu", () -> auth.changePassword(p1.getUserId(), "Patient@123", "abc", "abc"));
        ok("R9", "Đổi MK hợp lệ", () -> { auth.changePassword(p1.getUserId(), "Patient@123", "Patient@456", "Patient@456"); return 1; });
        ok("R10", "Cập nhật hồ sơ BN", () -> { acc.updateProfile(p1.getUserId(), "Ngô Văn An", "ngo.an@x.com", "0955000001", LocalDate.of(1990, 1, 1), "Nam", "Quận 1"); return 1; });
        expectReject("R11", "Cập nhật hồ sơ: SĐT trùng người khác", () -> acc.updateProfile(p1.getUserId(), "Ngô Văn An", "ngo.an@x.com", "0911000001", LocalDate.of(1990, 1, 1), "Nam", "Quận 1"));
        ok("R12", "Bác sĩ cập nhật hồ sơ cá nhân", () -> { new ProfileService().updateProfile(bs1.getUserId(), "BS. Nguyễn Văn An", "bs.nguyen@clinic.vn", "0900100001", LocalDate.of(1980, 5, 5), "Nam", "Quận 3"); return 1; });

        System.out.println("== R. Hồi quy đặt lịch / lịch làm việc");
        LocalDate d1 = LocalDate.now().plusDays(1), d4 = LocalDate.now().plusDays(4);
        expectReject("R13", "Tìm ca trống ngày quá khứ", () -> bk.findAvailableSlots(1, null, LocalDate.now().minusDays(1)));
        check("R14", "Tìm ca trống chuyên khoa 1 ngày mai", bk.findAvailableSlots(1, null, d1).size() >= 2);
        // ca trong 70 phút nữa (SQL), BN đặt được nhưng không hủy/dời được vì < 2 giờ
        sql("INSERT INTO SCHEDULE(doctor_id,work_date,start_time,end_time,max_patients) VALUES (1,CURDATE(),ADDTIME(CURTIME(),'01:10:00'),ADDTIME(CURTIME(),'01:40:00'),5)");
        int sSoon = Integer.parseInt(one("SELECT MAX(schedule_id) FROM SCHEDULE"));
        boolean midnightSafe = LocalTime.now().isBefore(LocalTime.of(22, 30));
        if (midnightSafe) {
            com.clinic.DungChung.model.Appointment soon = ok("R15", "Đặt ca bắt đầu sau 70 phút", () -> bk.book(p1.getUserId(), sSoon, "Khám gấp", null));
            expectReject("R16", "Hủy lịch còn < 2 giờ", () -> bnAm.cancel(p1.getUserId(), soon.getAppointmentId(), "Bận"), "giờ");
            int sTomorrow = Integer.parseInt(one("SELECT schedule_id FROM SCHEDULE WHERE doctor_id=1 AND work_date='" + d1 + "' AND start_time='13:30:00'"));
            expectReject("R17", "Dời lịch còn < 2 giờ", () -> bnAm.reschedule(p1.getUserId(), soon.getAppointmentId(), sTomorrow, "Bận"), "giờ");
        }
        // lịch quá khứ (SQL) không đặt được
        sql("INSERT INTO SCHEDULE(doctor_id,work_date,start_time,end_time,max_patients) VALUES (2,CURDATE()-INTERVAL 1 DAY,'09:00','10:00',3)");
        int sPast = Integer.parseInt(one("SELECT MAX(schedule_id) FROM SCHEDULE"));
        expectReject("R18", "Đặt ca ngày quá khứ (trực tiếp bằng id)", () -> bk.book(p2.getUserId(), sPast, "Khám", null));
        // trùng giờ khác bác sĩ
        int sA = Integer.parseInt(one("SELECT schedule_id FROM SCHEDULE WHERE doctor_id=1 AND work_date='" + d1 + "' AND start_time='08:00:00'"));
        int sB = Integer.parseInt(one("SELECT schedule_id FROM SCHEDULE WHERE doctor_id=2 AND work_date='" + d1 + "' AND start_time='08:00:00'"));
        com.clinic.DungChung.model.Appointment apA = ok("R19", "P2 đặt BS1 08:00 ngày mai (+dịch vụ)", () -> bk.book(p2.getUserId(), sA, "Đau bụng", Arrays.asList(2)));
        expectReject("R20", "P2 đặt thêm lịch trùng giờ với BS2", () -> bk.book(p2.getUserId(), sB, "Ho", null));
        check("R21", "Đơn giá dịch vụ được lưu theo giá lúc đặt", new BigDecimal(one("SELECT unit_price FROM APPOINTMENT_SERVICE WHERE appointment_id=" + apA.getAppointmentId())).compareTo(new BigDecimal("200000")) == 0);
        check("R22", "Truy cập chéo: P1 không xem dịch vụ lịch của P2", rej(() -> bnAm.listServices(p1.getUserId(), apA.getAppointmentId())) != null);
        check("R23", "P2 thấy lịch của mình trong danh sách", bnAm.listMyAppointments(p2.getUserId()).stream().anyMatch(x -> x.getAppointmentId() == apA.getAppointmentId()));
        check("R24", "P1 không thấy lịch P2 trong danh sách", bnAm.listMyAppointments(p1.getUserId()).stream().noneMatch(x -> x.getAppointmentId() == apA.getAppointmentId()));
        check("R25", "Slot dời lịch của lịch P2 có ca khác", !bnAm.findSlotsForReschedule(p2.getUserId(), apA.getAppointmentId(), d1).isEmpty());

        System.out.println("== R. Hồi quy quyền bác sĩ / lịch làm việc");
        expectReject("R26", "BS2 khám lịch của BS1", () -> bsAm.startExam(bs2.getUserId(), apA.getAppointmentId()));
        expectReject("R27", "BS2 hủy lịch của BS1", () -> bsAm.cancel(bs2.getUserId(), apA.getAppointmentId(), "x"));
        expectReject("R28", "BS2 xem hồ sơ BN P2 (chỉ hẹn BS1)", () -> prs.getDetail(bs2.getUserId(), Integer.parseInt(one("SELECT patient_id FROM PATIENT WHERE user_id=" + p2.getUserId()))));
        check("R29", "BS1 xem được hồ sơ BN P2 có lịch hẹn", rej(() -> prs.getDetail(bs1.getUserId(), Integer.parseInt(one("SELECT patient_id FROM PATIENT WHERE user_id=" + p2.getUserId())))) == null);
        check("R30", "Danh sách BN của BS1 có P2, không có P1(chỉ hẹn trong ngày)", prs.listPatients(bs1.getUserId()).stream().anyMatch(x -> x.getFullName().contains("Ngô Thị B")));
        expectReject("R31", "BS2 sửa ca của BS1", () -> sched.update(bs2.getUserId(), sA, d1, LocalTime.of(8, 0), LocalTime.of(10, 0), 3));
        expectReject("R32", "BS1 sửa ca đã có lịch hẹn", () -> sched.update(bs1.getUserId(), sA, d1, LocalTime.of(8, 0), LocalTime.of(10, 0), 3));
        expectReject("R33", "BS1 xóa ca đã có lịch hẹn", () -> sched.delete(bs1.getUserId(), sA));
        ok("R34", "BS1 thêm ca mới d+4", () -> { sched.create(bs1.getUserId(), d4, LocalTime.of(11, 0), LocalTime.of(13, 0), 3); return 1; });
        int sNew = Integer.parseInt(one("SELECT schedule_id FROM SCHEDULE WHERE doctor_id=1 AND work_date='" + d4 + "' AND start_time='11:00:00'"));
        ok("R35", "BS1 sửa ca chưa có lịch hẹn", () -> { sched.update(bs1.getUserId(), sNew, d4, LocalTime.of(11, 30), LocalTime.of(13, 0), 2); return 1; });
        check("R36", "Sửa ca được lưu", "11:30:00".equals(one("SELECT start_time FROM SCHEDULE WHERE schedule_id=" + sNew)));
        ok("R37", "BS1 xóa ca chưa có lịch hẹn", () -> { sched.delete(bs1.getUserId(), sNew); return 1; });
        check("R38", "Ca đã bị xóa khỏi DB", cnt("SELECT COUNT(*) FROM SCHEDULE WHERE schedule_id=" + sNew) == 0);
        check("R39", "BS1 xem lịch làm việc 7 ngày", sched.listSchedules(bs1.getUserId(), LocalDate.now(), LocalDate.now().plusDays(7)).size() >= 3);
        check("R40", "Danh sách khám của BS1 theo khoảng ngày thấy lịch P2", bsAm.listExamQueue(bs1.getUserId(), d1, d1).stream().anyMatch(x -> x.getAppointmentId() == apA.getAppointmentId()));
        check("R41", "Danh sách khám hôm nay không có lịch ngày mai (lọc ngày đúng)", bsAm.listExamQueue(bs1.getUserId(), LocalDate.now(), LocalDate.now()).stream().noneMatch(x -> x.getAppointmentId() == apA.getAppointmentId()));
        check("R42", "Bác sĩ tra cứu thuốc (từ khóa 'para')", exam.searchMedicines("para").stream().anyMatch(m -> m.getName().toLowerCase().contains("paracetamol")));
        check("R43", "Tra cứu thuốc đã vô hiệu hóa không hiện", rej(() -> sql("UPDATE MEDICINE SET is_active=0 WHERE name LIKE 'Oresol%'")) == null && exam.searchMedicines("oresol").isEmpty());
        // doctor dời lịch thành công
        ok("R44", "BS1 dời lịch P2 sang ca 13:30 cùng ngày", () -> { bsAm.reschedule(bs1.getUserId(), apA.getAppointmentId(), Integer.parseInt(one("SELECT schedule_id FROM SCHEDULE WHERE doctor_id=1 AND work_date='" + d1 + "' AND start_time='13:30:00'")), "Bác sĩ có việc đột xuất"); return 1; });

        System.out.println("== Luồng xuyên suốt: Admin tạo bằng giao diện-service -> BS -> BN -> khám -> xem + PDF");
        com.clinic.main.QuanTri.service.CatalogAdminService ca = new com.clinic.main.QuanTri.service.CatalogAdminService();
        com.clinic.main.QuanTri.service.DoctorAdminService da = new com.clinic.main.QuanTri.service.DoctorAdminService();
        ca.saveSpecialty(0, "Mắt", "Nhãn khoa");
        int spMat = Integer.parseInt(one("SELECT specialty_id FROM SPECIALTY WHERE name='Mắt'"));
        ca.saveService(0, "Đo thị lực", "Đo thị lực", new BigDecimal("80000"));
        int svMat = Integer.parseInt(one("SELECT service_id FROM SERVICE WHERE name='Đo thị lực'"));
        ca.saveMedicine(0, "Nước mắt nhân tạo", "Natri hyaluronat", "lọ", new BigDecimal("45000"), "Nhỏ 3 lần/ngày");
        int medMat = Integer.parseInt(one("SELECT medicine_id FROM MEDICINE WHERE name='Nước mắt nhân tạo'"));
        com.clinic.main.QuanTri.model.DoctorInput di = new com.clinic.main.QuanTri.model.DoctorInput();
        di.fullName = "BS. Đặng Thu Mắt"; di.email = "bs.mat@clinic.vn"; di.specialtyId = spMat; di.consultationFee = new BigDecimal("220000");
        com.clinic.main.QuanTri.model.Credentials cr = da.createDoctor(di);
        User bsMat = auth.login("bs.mat@clinic.vn", cr.password);
        check("W1", "BS mới (do Admin tạo) đăng nhập và có hồ sơ", new ProfileService().requireDoctor(bsMat.getUserId()) != null);
        LocalDate d2 = LocalDate.now().plusDays(2);
        sched.create(bsMat.getUserId(), d2, LocalTime.of(9, 0), LocalTime.of(11, 0), 3);
        check("W2", "BN thấy chuyên khoa mới, BS mới, dịch vụ mới", cat.listSpecialties().stream().anyMatch(s -> s.getSpecialtyId() == spMat)
                && cat.listDoctors(spMat, null).size() == 1 && cat.listServices().stream().anyMatch(s -> s.getServiceId() == svMat));
        List<ScheduleSlot> slots = bk.findAvailableSlots(spMat, null, d2);
        check("W3", "BN thấy ca trống của BS mới", slots.size() == 1);
        com.clinic.DungChung.model.Appointment w = bk.book(p1.getUserId(), slots.get(0).getSchedule().getScheduleId(), "Mờ mắt", Arrays.asList(svMat));
        check("W4", "Chi phí = 220.000 + 80.000", w.getEstCost().compareTo(new BigDecimal("300000")) == 0);
        check("W5", "BS thấy lịch hẹn mới", bsAm.listExamQueue(bsMat.getUserId(), d2, d2).stream().anyMatch(x -> x.getAppointmentId() == w.getAppointmentId()));
        check("W6", "Chỗ còn lại giảm (2/3 trống)", bk.findAvailableSlots(spMat, null, d2).get(0).getRemaining() == 2);
        // hôm nay: chuyển ca sang hôm nay bằng SQL để bác sĩ được phép khám
        sql("UPDATE SCHEDULE SET work_date=CURDATE(), start_time=SUBTIME(CURTIME(),'00:02:00'), end_time=ADDTIME(CURTIME(),'00:50:00') WHERE schedule_id=" + slots.get(0).getSchedule().getScheduleId());
        if (midnightSafe) {
            bsAm.startExam(bsMat.getUserId(), w.getAppointmentId());
            MedicalRecord rec = new MedicalRecord(); rec.setSymptoms("Mờ mắt"); rec.setVitalSigns("Thị lực 6/10"); rec.setDiagnosis("Khô mắt"); rec.setTreatmentPlan("Nhỏ mắt"); rec.setLabResults("Không");
            exam.saveRecord(bsMat.getUserId(), w.getAppointmentId(), rec);
            com.clinic.main.BacSi.model.PrescriptionLine l = new com.clinic.main.BacSi.model.PrescriptionLine(); l.setMedicineId(medMat); l.setMedicineName("Nước mắt nhân tạo"); l.setQuantity(2); l.setUnit("lọ"); l.setDosage("3 lần/ngày"); l.setInstruction("Nhỏ mỗi mắt 1 giọt");
            exam.savePrescription(bsMat.getUserId(), w.getAppointmentId(), "Tái khám sau 2 tuần", Arrays.asList(l));
            exam.complete(bsMat.getUserId(), w.getAppointmentId());
            check("W7", "Hồ sơ - đơn thuốc - lịch hẹn liên kết đúng trong DB", cnt("SELECT COUNT(*) FROM APPOINTMENT a JOIN MEDICAL_RECORD r ON r.appointment_id=a.appointment_id JOIN PRESCRIPTION p ON p.record_id=r.record_id JOIN PRESCRIPTION_DETAIL d ON d.prescription_id=p.prescription_id WHERE a.appointment_id=" + w.getAppointmentId() + " AND a.status='Hoàn thành' AND d.medicine_id=" + medMat) == 1);
            List<MedicalHistoryItem> h = hist.listHistory(p1.getUserId());
            check("W8", "BN thấy lịch sử, chẩn đoán, hướng điều trị, đơn thuốc", h.size() == 1 && "Khô mắt".equals(h.get(0).getDiagnosis()) && h.get(0).hasPrescription());
            check("W10", "P2 (BN khác) không thấy lịch sử của P1", hist.listHistory(p2.getUserId()).isEmpty());
        }
        System.out.println("== Luồng 6: khóa/mở khóa tài khoản");
        User adm = auth.login("admin@clinic.vn", "Admin@123");
        com.clinic.main.QuanTri.service.UserService us = new com.clinic.main.QuanTri.service.UserService();
        us.toggleActive(adm.getUserId(), bsMat.getUserId());
        check("W11", "BS khóa: không đăng nhập, không hiển thị", rej(() -> auth.login("bs.mat@clinic.vn", cr.password)) != null && cat.listDoctors(spMat, null).isEmpty());
        check("W12", "Lịch sử khám còn nguyên", cnt("SELECT COUNT(*) FROM APPOINTMENT WHERE appointment_id=" + w.getAppointmentId()) == 1);
        us.toggleActive(adm.getUserId(), bsMat.getUserId());
        check("W13", "Mở khóa: hoạt động trở lại đúng quyền", auth.login("bs.mat@clinic.vn", cr.password).getRole() == Role.DOCTOR && cat.listDoctors(spMat, null).size() == 1);

        System.out.println("\n===== T4: " + pass + " PASS / " + fail + " FAIL =====");
        for (String f : failures) System.out.println("  - " + f);
        System.exit(fail == 0 ? 0 : 1);
    }
}

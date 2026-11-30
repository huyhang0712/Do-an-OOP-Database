/* =====================================================================
   DỮ LIỆU MẪU MỞ RỘNG - ClinicBooking (SQL Server), để demo nhanh có sẵn lịch sử khám.
   Chạy SAU 01_schema.sql và 03_seed.sql.
   Thêm: 4 chuyên khoa, 6 bác sĩ, 17 bệnh nhân, 6 dịch vụ, 12 thuốc, ca làm việc (quá khứ + hôm nay + 7 ngày tới),
   lịch hẹn đã khám / đã hủy / sắp tới, hồ sơ khám, đơn thuốc, lịch sử trạng thái.
   Mật khẩu: bác sĩ Doctor@123, bệnh nhân Patient@123.
   Ngày tính theo NGÀY CHẠY file; nên chạy MỘT lần. Có "ca demo hôm nay" (00:00-23:59) để bác sĩ
   bấm "Bắt đầu khám" bất cứ lúc nào.
   ===================================================================== */
USE clinic_db;
GO
SET NOCOUNT ON;

DECLARE @pw_doctor  NVARCHAR(255) = N'pbkdf2$120000$3Y8OkArrZozHVoCTU6+CPg==$oHseydImrGXmGfBM6nQG3CiIHKYavxtiq1LGZsvr+7o=';
DECLARE @pw_patient NVARCHAR(255) = N'pbkdf2$120000$0aG//ZgLYlXZrlkDyKI4aQ==$5NjBEfN1nCAMoB4bMof3dzIXGLKXRjQ8tW1S0X/LkIQ=';
DECLARE @today DATE = CAST(GETDATE() AS date);

-- ---------------------------------------------------------------- chuyên khoa
INSERT INTO dbo.SPECIALTY (name, description)
SELECT t.n, t.d FROM (VALUES
  (N'Tiêu hóa',      N'Bệnh lý dạ dày, ruột, gan mật'),
  (N'Nội tiết',      N'Đái tháo đường, tuyến giáp, rối loạn chuyển hóa'),
  (N'Mắt',           N'Khám và điều trị các bệnh về mắt'),
  (N'Răng Hàm Mặt',  N'Nha khoa tổng quát')) AS t(n, d)
WHERE NOT EXISTS (SELECT 1 FROM dbo.SPECIALTY s WHERE s.name = t.n);

-- ---------------------------------------------------------------- dịch vụ
INSERT INTO dbo.SERVICE (name, description, price)
SELECT t.n, t.d, t.p FROM (VALUES
  (N'Siêu âm tim',          N'Siêu âm tim màu', 350000),
  (N'Nội soi dạ dày',       N'Nội soi dạ dày không đau', 700000),
  (N'Đo đường huyết',       N'Xét nghiệm đường huyết nhanh', 60000),
  (N'Chụp X-quang ngực',    N'X-quang ngực thẳng', 220000),
  (N'Khám mắt tổng quát',   N'Đo thị lực, nhãn áp', 180000),
  (N'Lấy cao răng',         N'Làm sạch cao răng', 250000)) AS t(n, d, p)
WHERE NOT EXISTS (SELECT 1 FROM dbo.SERVICE s WHERE s.name = t.n);

-- ---------------------------------------------------------------- thuốc
INSERT INTO dbo.MEDICINE (name, active_ing, unit, price, instruction)
SELECT t.n, t.a, t.u, t.p, t.i FROM (VALUES
  (N'Metformin 500mg',     N'Metformin', N'viên', 1500, N'Uống trong bữa ăn'),
  (N'Atorvastatin 20mg',   N'Atorvastatin', N'viên', 4000, N'Uống buổi tối'),
  (N'Amlodipine 5mg',      N'Amlodipine', N'viên', 2000, N'Uống buổi sáng'),
  (N'Salbutamol 2mg',      N'Salbutamol', N'viên', 1200, N'Uống khi khó thở theo chỉ định'),
  (N'Loperamide 2mg',      N'Loperamide', N'viên', 1000, N'Uống khi tiêu chảy'),
  (N'Domperidone 10mg',    N'Domperidone', N'viên', 1800, N'Uống trước ăn 15-30 phút'),
  (N'Azithromycin 250mg',  N'Azithromycin', N'viên', 6500, N'Uống đủ liệu trình'),
  (N'Prednisolone 5mg',    N'Prednisolone', N'viên', 900, N'Uống sau ăn sáng'),
  (N'Povidone iod 10%',    N'Povidone iod', N'chai', 25000, N'Dùng ngoài da'),
  (N'Canxi D3',            N'Canxi, Vitamin D3', N'viên', 2500, N'Uống sau ăn'),
  (N'Kẽm 10mg',            N'Kẽm gluconat', N'viên', 1300, N'Uống sau ăn'),
  (N'Nước mắt nhân tạo',   N'Natri hyaluronat', N'lọ', 45000, N'Nhỏ mỗi mắt 1 giọt, 3 lần/ngày')) AS t(n, a, u, p, i)
WHERE NOT EXISTS (SELECT 1 FROM dbo.MEDICINE m WHERE m.name = t.n);

-- ---------------------------------------------------------------- bác sĩ
INSERT INTO dbo.[USER] (full_name, email, password, phone, role, is_active)
SELECT t.n, t.e, @pw_doctor, t.p, N'doctor', 1 FROM (VALUES
  (N'BS. Võ Thanh Sơn',  N'bs.vo@clinic.vn',    N'0900100005'),
  (N'BS. Đặng Thu Hà',   N'bs.dang@clinic.vn',  N'0900100006'),
  (N'BS. Bùi Quang Huy', N'bs.bui@clinic.vn',   N'0900100007'),
  (N'BS. Ngô Mỹ Linh',   N'bs.ngo@clinic.vn',   N'0900100008'),
  (N'BS. Huỳnh Văn Tài', N'bs.huynh@clinic.vn', N'0900100009'),
  (N'BS. Đỗ Ngọc Mai',   N'bs.do@clinic.vn',    N'0900100010')) AS t(n, e, p)
WHERE NOT EXISTS (SELECT 1 FROM dbo.[USER] u WHERE u.email = t.e);

INSERT INTO dbo.DOCTOR (user_id, specialty_id, full_name, gender, qualification, experience, bio, consultation_fee)
SELECT u.user_id, (SELECT TOP (1) specialty_id FROM dbo.SPECIALTY WHERE name = t.sp), u.full_name, t.g, t.q, t.x, t.b, t.fee
FROM (VALUES
  (N'bs.vo@clinic.vn',    N'Tiêu hóa',      N'Nam', N'Bác sĩ chuyên khoa I Tiêu hóa', 11, N'Chuyên nội soi tiêu hóa.', 280000),
  (N'bs.dang@clinic.vn',  N'Nội tiết',      N'Nữ',  N'Thạc sĩ Nội tiết', 8, N'Điều trị đái tháo đường, tuyến giáp.', 260000),
  (N'bs.bui@clinic.vn',   N'Mắt',           N'Nam', N'Bác sĩ chuyên khoa II Nhãn khoa', 16, N'Điều trị tật khúc xạ, khô mắt.', 300000),
  (N'bs.ngo@clinic.vn',   N'Răng Hàm Mặt',  N'Nữ',  N'Bác sĩ Răng Hàm Mặt', 6, N'Nha khoa tổng quát và thẩm mỹ.', 220000),
  (N'bs.huynh@clinic.vn', N'Nội tổng quát', N'Nam', N'Bác sĩ chuyên khoa I Nội', 10, N'Khám sức khỏe tổng quát.', 190000),
  (N'bs.do@clinic.vn',    N'Tai Mũi Họng',  N'Nữ',  N'Thạc sĩ Tai Mũi Họng', 9, N'Viêm xoang, viêm họng mạn.', 240000)
) AS t(e, sp, g, q, x, b, fee)
JOIN dbo.[USER] u ON u.email = t.e
WHERE NOT EXISTS (SELECT 1 FROM dbo.DOCTOR d WHERE d.user_id = u.user_id);

-- ---------------------------------------------------------------- bệnh nhân (SĐT 0911000004 - 0911000020)
INSERT INTO dbo.[USER] (full_name, email, password, phone, role, is_active)
SELECT t.n, t.e, @pw_patient, t.p, N'patient', 1 FROM (VALUES
  (N'Phạm Minh Tuấn',      N'tuan.pham@example.com', N'0911000004'),
  (N'Lê Thị Thu Hương',    NULL, N'0911000005'),
  (N'Nguyễn Văn Đạt',      NULL, N'0911000006'),
  (N'Trần Thị Mai',        N'mai.tran@example.com', N'0911000007'),
  (N'Hoàng Quốc Bảo',      NULL, N'0911000008'),
  (N'Vũ Thị Ngọc Anh',     NULL, N'0911000009'),
  (N'Đinh Công Thành',     NULL, N'0911000010'),
  (N'Bùi Thị Lan Anh',     N'lananh.bui@example.com', N'0911000011'),
  (N'Phan Văn Long',       NULL, N'0911000012'),
  (N'Dương Thị Hạnh',      NULL, N'0911000013'),
  (N'Lý Hoàng Nam',        NULL, N'0911000014'),
  (N'Mai Thị Phượng',      NULL, N'0911000015'),
  (N'Trịnh Đức Minh',      NULL, N'0911000016'),
  (N'Cao Thị Yến',         NULL, N'0911000017'),
  (N'Tạ Quang Vinh',       NULL, N'0911000018'),
  (N'Hồ Thị Diễm',         NULL, N'0911000019'),
  (N'Châu Văn Khánh',      NULL, N'0911000020')) AS t(n, e, p)
WHERE NOT EXISTS (SELECT 1 FROM dbo.[USER] u WHERE u.phone = t.p);

INSERT INTO dbo.PATIENT (user_id, full_name, dob, gender, address)
SELECT u.user_id, u.full_name,
       DATEADD(DAY, CAST(RIGHT(u.phone, 2) AS int) * 317 + 2000, CAST('1970-01-01' AS date)),
       IIF(CAST(RIGHT(u.phone, 2) AS int) % 2 = 0, N'Nam', N'Nữ'),
       CHOOSE((CAST(RIGHT(u.phone, 2) AS int) % 4) + 1, N'Quận 1, TP.HCM', N'Quận 3, TP.HCM', N'Quận Bình Thạnh, TP.HCM', N'TP. Thủ Đức')
FROM dbo.[USER] u
WHERE u.role = N'patient' AND u.phone BETWEEN N'0911000004' AND N'0911000020'
  AND NOT EXISTS (SELECT 1 FROM dbo.PATIENT x WHERE x.user_id = u.user_id);

-- ---------------------------------------------------------------- ca làm việc
-- 7 ngày tới: ca sáng 08:00-10:30 và chiều 13:30-16:00 cho mọi bác sĩ có tài khoản
INSERT INTO dbo.SCHEDULE (doctor_id, work_date, start_time, end_time, max_patients)
SELECT d.doctor_id, DATEADD(DAY, n.k, @today), s.st, s.et, 6
FROM dbo.DOCTOR d
CROSS JOIN (VALUES (1), (2), (3), (4), (5), (6), (7)) AS n(k)
CROSS JOIN (VALUES (CAST('08:00:00' AS time(0)), CAST('10:30:00' AS time(0))),
                   (CAST('13:30:00' AS time(0)), CAST('16:00:00' AS time(0)))) AS s(st, et)
WHERE d.user_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM dbo.SCHEDULE x WHERE x.doctor_id = d.doctor_id
                  AND x.work_date = DATEADD(DAY, n.k, @today) AND x.start_time = s.st);
-- 10 ngày đã qua: ca sáng (để có lịch sử khám)
INSERT INTO dbo.SCHEDULE (doctor_id, work_date, start_time, end_time, max_patients)
SELECT d.doctor_id, DATEADD(DAY, -n.k, @today), CAST('08:00:00' AS time(0)), CAST('10:30:00' AS time(0)), 6
FROM dbo.DOCTOR d
CROSS JOIN (VALUES (1), (2), (3), (4), (5), (6), (7), (8), (9), (10)) AS n(k)
WHERE d.user_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM dbo.SCHEDULE x WHERE x.doctor_id = d.doctor_id
                  AND x.work_date = DATEADD(DAY, -n.k, @today) AND x.start_time = CAST('08:00:00' AS time(0)));
-- Hôm nay: ca demo cả ngày để bác sĩ bắt đầu khám bất cứ lúc nào
INSERT INTO dbo.SCHEDULE (doctor_id, work_date, start_time, end_time, max_patients)
SELECT d.doctor_id, @today, CAST('00:00:00' AS time(0)), CAST('23:59:00' AS time(0)), 20
FROM dbo.DOCTOR d
WHERE d.user_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM dbo.SCHEDULE x WHERE x.doctor_id = d.doctor_id AND x.work_date = @today
                  AND x.start_time = CAST('00:00:00' AS time(0)));

-- ---------------------------------------------------------------- lịch hẹn
-- Quy tắc ghép: mỗi bệnh nhân (0911000001-0911000099) chỉ có tối đa 1 lịch / ngày.
-- Quá khứ: phần lớn "Hoàn thành", 1/5 "Đã hủy"
INSERT INTO dbo.APPOINTMENT (patient_id, schedule_id, reason, status, est_cost)
SELECT p.patient_id, s.schedule_id,
       CHOOSE(((p.patient_id + s.schedule_id) % 6) + 1, N'Sốt, ho kéo dài', N'Đau bụng, đầy hơi', N'Đau đầu, chóng mặt',
              N'Khám sức khỏe định kỳ', N'Ngứa, nổi mẩn da', N'Đau họng, nghẹt mũi'),
       IIF((p.patient_id + s.schedule_id) % 5 = 0, N'Đã hủy', N'Hoàn thành'), d.consultation_fee + 150000
FROM dbo.PATIENT p
JOIN dbo.[USER] pu ON pu.user_id = p.user_id AND pu.phone BETWEEN N'0911000001' AND N'0911000099'
JOIN dbo.SCHEDULE s ON s.work_date < @today AND s.start_time = CAST('08:00:00' AS time(0)) AND s.end_time = CAST('10:30:00' AS time(0))
JOIN dbo.DOCTOR d ON d.doctor_id = s.doctor_id AND d.user_id IS NOT NULL
WHERE (p.patient_id + DATEDIFF(DAY, s.work_date, @today)) % 10 = d.doctor_id % 10
  AND NOT EXISTS (SELECT 1 FROM dbo.APPOINTMENT a WHERE a.patient_id = p.patient_id AND a.schedule_id = s.schedule_id);
-- Hôm nay (ca demo): "Đã xác nhận" để bác sĩ bấm Bắt đầu khám
INSERT INTO dbo.APPOINTMENT (patient_id, schedule_id, reason, status, est_cost)
SELECT p.patient_id, s.schedule_id,
       CHOOSE(((p.patient_id + s.schedule_id) % 4) + 1, N'Đau bụng âm ỉ', N'Ho và sổ mũi', N'Mệt mỏi, mất ngủ', N'Tái khám theo hẹn'),
       N'Đã xác nhận', d.consultation_fee + 150000
FROM dbo.PATIENT p
JOIN dbo.[USER] pu ON pu.user_id = p.user_id AND pu.phone BETWEEN N'0911000001' AND N'0911000099'
JOIN dbo.SCHEDULE s ON s.work_date = @today AND s.start_time = CAST('00:00:00' AS time(0))
JOIN dbo.DOCTOR d ON d.doctor_id = s.doctor_id AND d.user_id IS NOT NULL
WHERE p.patient_id % 10 = d.doctor_id % 10
  AND NOT EXISTS (SELECT 1 FROM dbo.APPOINTMENT a WHERE a.patient_id = p.patient_id AND a.schedule_id = s.schedule_id);
-- 4 ngày tới (ca sáng): "Đã xác nhận", 1/7 "Đã hủy"
INSERT INTO dbo.APPOINTMENT (patient_id, schedule_id, reason, status, est_cost)
SELECT p.patient_id, s.schedule_id,
       CHOOSE(((p.patient_id + s.schedule_id) % 5) + 1, N'Khám tổng quát', N'Đau lưng', N'Tái khám huyết áp', N'Đau răng', N'Mỏi mắt'),
       IIF((p.patient_id + s.schedule_id) % 7 = 0, N'Đã hủy', N'Đã xác nhận'), d.consultation_fee + 150000
FROM dbo.PATIENT p
JOIN dbo.[USER] pu ON pu.user_id = p.user_id AND pu.phone BETWEEN N'0911000001' AND N'0911000099'
JOIN dbo.SCHEDULE s ON s.work_date BETWEEN DATEADD(DAY, 1, @today) AND DATEADD(DAY, 4, @today)
                   AND s.start_time = CAST('08:00:00' AS time(0)) AND s.end_time = CAST('10:30:00' AS time(0))
JOIN dbo.DOCTOR d ON d.doctor_id = s.doctor_id AND d.user_id IS NOT NULL
WHERE (p.patient_id + DATEDIFF(DAY, @today, s.work_date)) % 10 = d.doctor_id % 10
  AND NOT EXISTS (SELECT 1 FROM dbo.APPOINTMENT a WHERE a.patient_id = p.patient_id AND a.schedule_id = s.schedule_id);

-- dịch vụ đã chọn của các lịch hẹn mẫu: "Khám tổng quát" theo giá hiện tại
INSERT INTO dbo.APPOINTMENT_SERVICE (appointment_id, service_id, unit_price)
SELECT a.appointment_id, sv.service_id, sv.price
FROM dbo.APPOINTMENT a
JOIN dbo.PATIENT p ON p.patient_id = a.patient_id
JOIN dbo.[USER] pu ON pu.user_id = p.user_id AND pu.phone BETWEEN N'0911000001' AND N'0911000099'
JOIN dbo.SERVICE sv ON sv.name = N'Khám tổng quát'
WHERE NOT EXISTS (SELECT 1 FROM dbo.APPOINTMENT_SERVICE x WHERE x.appointment_id = a.appointment_id);

-- ---------------------------------------------------------------- lịch sử trạng thái
-- (1) lúc đặt lịch: null -> Đã xác nhận (do bệnh nhân)
INSERT INTO dbo.APPOINTMENT_HISTORY (appointment_id, changed_id, old_status, new_status, reason, changed_at)
SELECT a.appointment_id, pu.user_id, NULL, N'Đã xác nhận', N'Bệnh nhân đặt lịch khám',
       CAST(CONCAT(CONVERT(varchar(10), DATEADD(DAY, -2, s.work_date), 23), ' 09:00:00') AS datetime2(0))
FROM dbo.APPOINTMENT a
JOIN dbo.PATIENT p ON p.patient_id = a.patient_id
JOIN dbo.[USER] pu ON pu.user_id = p.user_id AND pu.phone BETWEEN N'0911000001' AND N'0911000099'
JOIN dbo.SCHEDULE s ON s.schedule_id = a.schedule_id
WHERE NOT EXISTS (SELECT 1 FROM dbo.APPOINTMENT_HISTORY h WHERE h.appointment_id = a.appointment_id AND h.old_status IS NULL);
-- (2) bác sĩ bắt đầu khám
INSERT INTO dbo.APPOINTMENT_HISTORY (appointment_id, changed_id, old_status, new_status, reason, changed_at)
SELECT a.appointment_id, du.user_id, N'Đã xác nhận', N'Đang khám', N'Bác sĩ bắt đầu khám',
       CAST(CONCAT(CONVERT(varchar(10), s.work_date, 23), ' ', CONVERT(varchar(8), s.start_time, 108)) AS datetime2(0))
FROM dbo.APPOINTMENT a
JOIN dbo.PATIENT p ON p.patient_id = a.patient_id
JOIN dbo.[USER] pu ON pu.user_id = p.user_id AND pu.phone BETWEEN N'0911000001' AND N'0911000099'
JOIN dbo.SCHEDULE s ON s.schedule_id = a.schedule_id
JOIN dbo.DOCTOR d ON d.doctor_id = s.doctor_id
JOIN dbo.[USER] du ON du.user_id = d.user_id
WHERE a.status = N'Hoàn thành'
  AND NOT EXISTS (SELECT 1 FROM dbo.APPOINTMENT_HISTORY h WHERE h.appointment_id = a.appointment_id AND h.new_status = N'Đang khám');
-- (3) hoàn thành
INSERT INTO dbo.APPOINTMENT_HISTORY (appointment_id, changed_id, old_status, new_status, reason, changed_at)
SELECT a.appointment_id, du.user_id, N'Đang khám', N'Hoàn thành', N'Hoàn thành lượt khám',
       DATEADD(MINUTE, 30, CAST(CONCAT(CONVERT(varchar(10), s.work_date, 23), ' ', CONVERT(varchar(8), s.start_time, 108)) AS datetime2(0)))
FROM dbo.APPOINTMENT a
JOIN dbo.PATIENT p ON p.patient_id = a.patient_id
JOIN dbo.[USER] pu ON pu.user_id = p.user_id AND pu.phone BETWEEN N'0911000001' AND N'0911000099'
JOIN dbo.SCHEDULE s ON s.schedule_id = a.schedule_id
JOIN dbo.DOCTOR d ON d.doctor_id = s.doctor_id
JOIN dbo.[USER] du ON du.user_id = d.user_id
WHERE a.status = N'Hoàn thành'
  AND NOT EXISTS (SELECT 1 FROM dbo.APPOINTMENT_HISTORY h WHERE h.appointment_id = a.appointment_id AND h.new_status = N'Hoàn thành');
-- (4) hủy (do bệnh nhân)
INSERT INTO dbo.APPOINTMENT_HISTORY (appointment_id, changed_id, old_status, new_status, reason, changed_at)
SELECT a.appointment_id, pu.user_id, N'Đã xác nhận', N'Đã hủy', N'Bệnh nhân hủy lịch. Lý do: Bận việc đột xuất',
       CAST(CONCAT(CONVERT(varchar(10), DATEADD(DAY, -1, s.work_date), 23), ' 10:00:00') AS datetime2(0))
FROM dbo.APPOINTMENT a
JOIN dbo.PATIENT p ON p.patient_id = a.patient_id
JOIN dbo.[USER] pu ON pu.user_id = p.user_id AND pu.phone BETWEEN N'0911000001' AND N'0911000099'
JOIN dbo.SCHEDULE s ON s.schedule_id = a.schedule_id
WHERE a.status = N'Đã hủy'
  AND NOT EXISTS (SELECT 1 FROM dbo.APPOINTMENT_HISTORY h WHERE h.appointment_id = a.appointment_id AND h.new_status = N'Đã hủy');

-- ---------------------------------------------------------------- hồ sơ khám + đơn thuốc cho các lượt đã hoàn thành
INSERT INTO dbo.MEDICAL_RECORD (appointment_id, symptoms, vital_signs, clinical_note, diagnosis, treatment_plan, lab_results)
SELECT a.appointment_id,
       CHOOSE((a.appointment_id % 5) + 1, N'Sốt nhẹ, ho khan 3 ngày', N'Đau thượng vị, đầy hơi sau ăn', N'Đau đầu, chóng mặt khi đứng dậy',
              N'Nổi mẩn ngứa ở tay chân', N'Đau họng, nuốt vướng'),
       CHOOSE((a.appointment_id % 3) + 1, N'Nhiệt độ 37.8°C, mạch 88, huyết áp 120/80', N'Nhiệt độ 36.8°C, mạch 76, huyết áp 110/70',
              N'Nhiệt độ 37.2°C, mạch 82, huyết áp 130/85'),
       N'Khám lâm sàng, không có dấu hiệu nặng',
       CHOOSE((a.appointment_id % 5) + 1, N'Viêm đường hô hấp trên', N'Viêm dạ dày', N'Rối loạn tiền đình nhẹ', N'Viêm da dị ứng', N'Viêm họng cấp'),
       CHOOSE((a.appointment_id % 5) + 1, N'Nghỉ ngơi, uống nhiều nước', N'Ăn uống điều độ, tránh đồ cay', N'Ngủ đủ giấc, tái khám sau 1 tuần',
              N'Tránh tiếp xúc chất gây dị ứng', N'Súc họng nước muối, giữ ấm'),
       IIF(a.appointment_id % 4 = 0, N'Công thức máu bình thường', NULL)
FROM dbo.APPOINTMENT a
JOIN dbo.PATIENT p ON p.patient_id = a.patient_id
JOIN dbo.[USER] pu ON pu.user_id = p.user_id AND pu.phone BETWEEN N'0911000001' AND N'0911000099'
WHERE a.status = N'Hoàn thành'
  AND NOT EXISTS (SELECT 1 FROM dbo.MEDICAL_RECORD r WHERE r.appointment_id = a.appointment_id);

INSERT INTO dbo.PRESCRIPTION (record_id, presc_date, note)
SELECT r.record_id, s.work_date, N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'
FROM dbo.MEDICAL_RECORD r
JOIN dbo.APPOINTMENT a ON a.appointment_id = r.appointment_id
JOIN dbo.PATIENT p ON p.patient_id = a.patient_id
JOIN dbo.[USER] pu ON pu.user_id = p.user_id AND pu.phone BETWEEN N'0911000001' AND N'0911000099'
JOIN dbo.SCHEDULE s ON s.schedule_id = a.schedule_id
WHERE NOT EXISTS (SELECT 1 FROM dbo.PRESCRIPTION x WHERE x.record_id = r.record_id);

-- thuốc chính (theo chẩn đoán)
INSERT INTO dbo.PRESCRIPTION_DETAIL (prescription_id, medicine_id, quantity, unit, dosage, instruction)
SELECT pr.prescription_id, m.medicine_id, 10, m.unit,
       CHOOSE((r.record_id % 4) + 1, N'1 viên x 3 lần/ngày', N'2 viên x 2 lần/ngày', N'1 viên x 2 lần/ngày', N'1 viên/ngày'),
       m.instruction
FROM dbo.PRESCRIPTION pr
JOIN dbo.MEDICAL_RECORD r ON r.record_id = pr.record_id
JOIN dbo.APPOINTMENT a ON a.appointment_id = r.appointment_id
JOIN dbo.PATIENT p ON p.patient_id = a.patient_id
JOIN dbo.[USER] pu ON pu.user_id = p.user_id AND pu.phone BETWEEN N'0911000001' AND N'0911000099'
JOIN dbo.MEDICINE m ON m.name = CHOOSE((r.record_id % 5) + 1, N'Paracetamol 500mg', N'Omeprazole 20mg', N'Domperidone 10mg',
                                        N'Cetirizine 10mg', N'Ibuprofen 400mg')
WHERE NOT EXISTS (SELECT 1 FROM dbo.PRESCRIPTION_DETAIL x WHERE x.prescription_id = pr.prescription_id AND x.medicine_id = m.medicine_id);
-- thuốc bổ trợ: Vitamin C cho mọi đơn
INSERT INTO dbo.PRESCRIPTION_DETAIL (prescription_id, medicine_id, quantity, unit, dosage, instruction)
SELECT pr.prescription_id, m.medicine_id, 14, m.unit, N'1 viên/ngày', m.instruction
FROM dbo.PRESCRIPTION pr
JOIN dbo.MEDICAL_RECORD r ON r.record_id = pr.record_id
JOIN dbo.APPOINTMENT a ON a.appointment_id = r.appointment_id
JOIN dbo.PATIENT p ON p.patient_id = a.patient_id
JOIN dbo.[USER] pu ON pu.user_id = p.user_id AND pu.phone BETWEEN N'0911000001' AND N'0911000099'
JOIN dbo.MEDICINE m ON m.name = N'Vitamin C 500mg'
WHERE NOT EXISTS (SELECT 1 FROM dbo.PRESCRIPTION_DETAIL x WHERE x.prescription_id = pr.prescription_id AND x.medicine_id = m.medicine_id);
GO

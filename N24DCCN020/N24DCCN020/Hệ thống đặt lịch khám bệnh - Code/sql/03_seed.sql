/* =====================================================================
   DỮ LIỆU MẪU TỐI THIỂU - ClinicBooking (SQL Server). Chạy SAU 01_schema.sql.
   Chạy lại nhiều lần không bị trùng. Mật khẩu đã băm PBKDF2 (đúng cơ chế PasswordUtil).
     Admin    : admin@clinic.vn               / Admin@123
     Bác sĩ   : bs.nguyen@clinic.vn ... (4 BS) / Doctor@123
     Bệnh nhân: 0911000001 ... 0911000003      / Patient@123
   Ca làm việc được tạo cho 5 ngày tới tính từ ngày chạy.
   ===================================================================== */
USE clinic_db;
GO
SET NOCOUNT ON;

DECLARE @pw_admin   NVARCHAR(255) = N'pbkdf2$120000$qctWWP3exHV/8HFpssHDlQ==$uQy6B7YW6iYN88auiVIOFRTB82wA5w546ryDhSGqOYI=';
DECLARE @pw_doctor  NVARCHAR(255) = N'pbkdf2$120000$3Y8OkArrZozHVoCTU6+CPg==$oHseydImrGXmGfBM6nQG3CiIHKYavxtiq1LGZsvr+7o=';
DECLARE @pw_patient NVARCHAR(255) = N'pbkdf2$120000$0aG//ZgLYlXZrlkDyKI4aQ==$5NjBEfN1nCAMoB4bMof3dzIXGLKXRjQ8tW1S0X/LkIQ=';

-- Chuyên khoa
INSERT INTO dbo.SPECIALTY (name, description)
SELECT t.n, t.d FROM (VALUES
  (N'Nội tổng quát', N'Khám và điều trị các bệnh nội khoa thường gặp'),
  (N'Nhi khoa',      N'Chăm sóc sức khỏe trẻ em từ sơ sinh đến 15 tuổi'),
  (N'Da liễu',       N'Điều trị các bệnh về da, tóc, móng'),
  (N'Tai Mũi Họng',  N'Khám và điều trị bệnh tai, mũi, họng'),
  (N'Tim mạch',      N'Tầm soát và điều trị bệnh lý tim mạch')) AS t(n, d)
WHERE NOT EXISTS (SELECT 1 FROM dbo.SPECIALTY s WHERE s.name = t.n);

-- Dịch vụ
INSERT INTO dbo.SERVICE (name, description, price)
SELECT t.n, t.d, t.p FROM (VALUES
  (N'Khám tổng quát',        N'Khám lâm sàng tổng quát', 150000),
  (N'Xét nghiệm máu cơ bản', N'Công thức máu, đường huyết', 200000),
  (N'Siêu âm ổ bụng',        N'Siêu âm tổng quát ổ bụng', 250000),
  (N'Điện tâm đồ',           N'Đo điện tim 12 chuyển đạo', 180000),
  (N'Nội soi tai mũi họng',  N'Nội soi chẩn đoán', 300000)) AS t(n, d, p)
WHERE NOT EXISTS (SELECT 1 FROM dbo.SERVICE s WHERE s.name = t.n);

-- Danh mục thuốc
INSERT INTO dbo.MEDICINE (name, active_ing, unit, price, instruction)
SELECT t.n, t.a, t.u, t.p, t.i FROM (VALUES
  (N'Paracetamol 500mg', N'Paracetamol', N'viên', 1000, N'Uống sau ăn, cách nhau 4-6 giờ'),
  (N'Amoxicillin 500mg', N'Amoxicillin', N'viên', 2500, N'Uống đủ liều theo chỉ định'),
  (N'Cetirizine 10mg',   N'Cetirizine', N'viên', 1500, N'Uống buổi tối'),
  (N'Omeprazole 20mg',   N'Omeprazole', N'viên', 3000, N'Uống trước ăn sáng 30 phút'),
  (N'Vitamin C 500mg',   N'Acid ascorbic', N'viên', 800, N'Uống sau ăn'),
  (N'Oresol',            N'Muối khoáng + glucose', N'gói', 3500, N'Pha với 200ml nước sạch'),
  (N'Ibuprofen 400mg',   N'Ibuprofen', N'viên', 2000, N'Uống sau ăn no'),
  (N'Loratadine 10mg',   N'Loratadine', N'viên', 1800, N'Ngày 1 viên')) AS t(n, a, u, p, i)
WHERE NOT EXISTS (SELECT 1 FROM dbo.MEDICINE m WHERE m.name = t.n);

-- Tài khoản admin
INSERT INTO dbo.[USER] (full_name, email, password, phone, role, is_active)
SELECT N'Quản trị viên', N'admin@clinic.vn', @pw_admin, N'0900000001', N'admin', 1
WHERE NOT EXISTS (SELECT 1 FROM dbo.[USER] WHERE email = N'admin@clinic.vn');

-- Tài khoản bác sĩ + hồ sơ bác sĩ
INSERT INTO dbo.[USER] (full_name, email, password, phone, role, is_active)
SELECT t.n, t.e, @pw_doctor, t.p, N'doctor', 1 FROM (VALUES
  (N'BS. Nguyễn Văn An',  N'bs.nguyen@clinic.vn', N'0900100001'),
  (N'BS. Trần Thị Bình',  N'bs.tran@clinic.vn',   N'0900100002'),
  (N'BS. Lê Minh Châu',   N'bs.le@clinic.vn',     N'0900100003'),
  (N'BS. Phạm Quốc Dũng', N'bs.pham@clinic.vn',   N'0900100004')) AS t(n, e, p)
WHERE NOT EXISTS (SELECT 1 FROM dbo.[USER] u WHERE u.email = t.e);

INSERT INTO dbo.DOCTOR (user_id, specialty_id, full_name, gender, qualification, experience, bio, consultation_fee)
SELECT u.user_id, (SELECT TOP (1) specialty_id FROM dbo.SPECIALTY WHERE name = t.sp), u.full_name, t.g, t.q, t.x, t.b, t.fee
FROM (VALUES
  (N'bs.nguyen@clinic.vn', N'Nội tổng quát', N'Nam', N'Bác sĩ chuyên khoa I Nội tổng quát', 12, N'Hơn 12 năm kinh nghiệm khám nội tổng quát.', 200000),
  (N'bs.tran@clinic.vn',   N'Nhi khoa',      N'Nữ',  N'Thạc sĩ - Bác sĩ Nhi khoa', 9, N'Tận tâm với sức khỏe trẻ em.', 250000),
  (N'bs.le@clinic.vn',     N'Da liễu',       N'Nữ',  N'Bác sĩ chuyên khoa II Da liễu', 15, N'Chuyên điều trị mụn, viêm da, dị ứng.', 300000),
  (N'bs.pham@clinic.vn',   N'Tim mạch',      N'Nam', N'Tiến sĩ - Bác sĩ Tim mạch', 20, N'Nhiều năm công tác tại bệnh viện tuyến trung ương.', 350000)
) AS t(e, sp, g, q, x, b, fee)
JOIN dbo.[USER] u ON u.email = t.e
WHERE NOT EXISTS (SELECT 1 FROM dbo.DOCTOR d WHERE d.user_id = u.user_id);

-- Bệnh nhân (đăng nhập bằng SĐT) + hồ sơ bệnh nhân
INSERT INTO dbo.[USER] (full_name, email, password, phone, role, is_active)
SELECT t.n, NULL, @pw_patient, t.p, N'patient', 1 FROM (VALUES
  (N'Nguyễn Thị Hoa', N'0911000001'),
  (N'Trần Văn Khoa',  N'0911000002'),
  (N'Lê Thị Lan',     N'0911000003')) AS t(n, p)
WHERE NOT EXISTS (SELECT 1 FROM dbo.[USER] u WHERE u.phone = t.p);

INSERT INTO dbo.PATIENT (user_id, full_name, dob, gender, address)
SELECT u.user_id, u.full_name, CAST(t.dob AS date), t.g, t.a FROM (VALUES
  (N'0911000001', '1992-05-14', N'Nữ',  N'Quận 1, TP.HCM'),
  (N'0911000002', '1985-11-02', N'Nam', N'Quận 7, TP.HCM'),
  (N'0911000003', '2001-08-23', N'Nữ',  N'TP. Thủ Đức')) AS t(p, dob, g, a)
JOIN dbo.[USER] u ON u.phone = t.p
WHERE NOT EXISTS (SELECT 1 FROM dbo.PATIENT x WHERE x.user_id = u.user_id);

-- Ca làm việc mẫu: mỗi bác sĩ, 5 ngày tới, ca sáng 08:00-10:30 và ca chiều 13:30-16:00
INSERT INTO dbo.SCHEDULE (doctor_id, work_date, start_time, end_time, max_patients)
SELECT d.doctor_id, DATEADD(DAY, n.k, CAST(GETDATE() AS date)), s.st, s.et, 6
FROM dbo.DOCTOR d
CROSS JOIN (VALUES (1), (2), (3), (4), (5)) AS n(k)
CROSS JOIN (VALUES (CAST('08:00:00' AS time(0)), CAST('10:30:00' AS time(0))),
                   (CAST('13:30:00' AS time(0)), CAST('16:00:00' AS time(0)))) AS s(st, et)
WHERE d.user_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM dbo.SCHEDULE x WHERE x.doctor_id = d.doctor_id
                  AND x.work_date = DATEADD(DAY, n.k, CAST(GETDATE() AS date)) AND x.start_time = s.st);
GO

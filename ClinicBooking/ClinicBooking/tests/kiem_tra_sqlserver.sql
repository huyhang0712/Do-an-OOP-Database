/* Chạy trong SSMS sau 01_schema.sql và 03_seed.sql để kiểm tra nhanh database. */
USE clinic_db;
GO
-- 1) 14 bảng phải có đủ
SELECT name FROM sys.tables ORDER BY name;
-- 2) Số dòng dữ liệu mẫu (sau 03_seed.sql: USER=8, DOCTOR=4, PATIENT=3, SPECIALTY=5, SERVICE=5, MEDICINE=8, SCHEDULE=40, SYSTEM_CONFIG=8)
SELECT 'USER' AS bang, COUNT(*) AS so_dong FROM dbo.[USER]
UNION ALL SELECT 'DOCTOR', COUNT(*) FROM dbo.DOCTOR
UNION ALL SELECT 'PATIENT', COUNT(*) FROM dbo.PATIENT
UNION ALL SELECT 'SPECIALTY', COUNT(*) FROM dbo.SPECIALTY
UNION ALL SELECT 'SERVICE', COUNT(*) FROM dbo.SERVICE
UNION ALL SELECT 'MEDICINE', COUNT(*) FROM dbo.MEDICINE
UNION ALL SELECT 'SCHEDULE', COUNT(*) FROM dbo.SCHEDULE
UNION ALL SELECT 'SYSTEM_CONFIG', COUNT(*) FROM dbo.SYSTEM_CONFIG;
-- 3) Tiếng Việt phải hiển thị đúng (không có dấu ?)
SELECT TOP (5) full_name, email, role FROM dbo.[USER];
SELECT TOP (5) name FROM dbo.SPECIALTY;
-- 4) Ràng buộc đã tạo
SELECT name, type_desc FROM sys.check_constraints ORDER BY name;
SELECT name FROM sys.indexes WHERE is_unique = 1 AND object_id IN (OBJECT_ID(N'dbo.[USER]'), OBJECT_ID(N'dbo.DOCTOR'), OBJECT_ID(N'dbo.PATIENT')) AND name IS NOT NULL;
-- 5) Phải bị TỪ CHỐI (báo lỗi CHECK): giá dịch vụ âm
-- INSERT INTO dbo.SERVICE(name, price) VALUES (N'Thử', -5);
GO

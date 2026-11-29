/* =====================================================================
   TẠO TÀI KHOẢN SQL CHO ỨNG DỤNG (dùng khi đăng nhập bằng SQL Server Authentication)
   Chạy SAU 01_schema.sql, bằng tài khoản có quyền sysadmin (ví dụ Windows Authentication trong SSMS).
   Yêu cầu: server đã bật chế độ "SQL Server and Windows Authentication mode" (xem README).
   Tài khoản tạo ra:  clinic_app / Clinic@12345   (khớp với db.properties mặc định)
   ===================================================================== */
USE master;
GO
IF NOT EXISTS (SELECT 1 FROM sys.sql_logins WHERE name = N'clinic_app')
    CREATE LOGIN clinic_app WITH PASSWORD = N'Clinic@12345', CHECK_POLICY = OFF;
GO
USE clinic_db;
GO
IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'clinic_app')
    CREATE USER clinic_app FOR LOGIN clinic_app;
GO
ALTER ROLE db_owner ADD MEMBER clinic_app;
GO

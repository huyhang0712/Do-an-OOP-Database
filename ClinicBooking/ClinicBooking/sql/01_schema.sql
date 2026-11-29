/* =====================================================================
   SCHEMA SQL SERVER - ClinicBooking  (SQL Server 2016 trở lên)
   Chạy trong SQL Server Management Studio (SSMS): mở file, bấm Execute (F5).
   Cần quyền tạo database. Chạy lại nhiều lần không bị lỗi (có kiểm tra tồn tại).
   Lưu ý: toàn bộ chữ tiếng Việt dùng kiểu NVARCHAR và literal N'...'.
   ===================================================================== */
IF DB_ID(N'clinic_db') IS NULL
    CREATE DATABASE clinic_db COLLATE Vietnamese_CI_AS;
GO
USE clinic_db;
GO

IF OBJECT_ID(N'dbo.[USER]', N'U') IS NULL
CREATE TABLE dbo.[USER] (
    user_id    INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_user PRIMARY KEY,
    full_name  NVARCHAR(100) NOT NULL,
    email      NVARCHAR(100) NULL,
    password   NVARCHAR(255) NOT NULL,
    phone      NVARCHAR(15)  NULL,
    role       NVARCHAR(20)  NOT NULL,
    is_active  BIT NOT NULL CONSTRAINT df_user_active DEFAULT 1,
    CONSTRAINT chk_user_role CHECK (role IN (N'admin', N'doctor', N'patient')),
    CONSTRAINT chk_user_contact CHECK (email IS NOT NULL OR phone IS NOT NULL)
);
GO
-- SQL Server chỉ cho 1 giá trị NULL trong UNIQUE thường, nên dùng filtered unique index để cho phép nhiều NULL
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'uq_user_email' AND object_id = OBJECT_ID(N'dbo.[USER]'))
    CREATE UNIQUE INDEX uq_user_email ON dbo.[USER](email) WHERE email IS NOT NULL;
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'uq_user_phone' AND object_id = OBJECT_ID(N'dbo.[USER]'))
    CREATE UNIQUE INDEX uq_user_phone ON dbo.[USER](phone) WHERE phone IS NOT NULL;
GO

IF OBJECT_ID(N'dbo.SYSTEM_CONFIG', N'U') IS NULL
CREATE TABLE dbo.SYSTEM_CONFIG (
    config_id    INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_system_config PRIMARY KEY,
    config_key   NVARCHAR(100) NOT NULL CONSTRAINT uq_config_key UNIQUE,
    config_value NVARCHAR(255) NOT NULL,
    description  NVARCHAR(255) NULL
);
GO

IF OBJECT_ID(N'dbo.SPECIALTY', N'U') IS NULL
CREATE TABLE dbo.SPECIALTY (
    specialty_id INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_specialty PRIMARY KEY,
    name         NVARCHAR(100) NOT NULL CONSTRAINT uq_specialty_name UNIQUE,
    description  NVARCHAR(MAX) NULL,
    is_active    BIT NOT NULL CONSTRAINT df_specialty_active DEFAULT 1
);
GO

IF OBJECT_ID(N'dbo.PATIENT', N'U') IS NULL
CREATE TABLE dbo.PATIENT (
    patient_id INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_patient PRIMARY KEY,
    user_id    INT NULL CONSTRAINT fk_patient_user FOREIGN KEY REFERENCES dbo.[USER](user_id),
    full_name  NVARCHAR(100) NOT NULL,
    dob        DATE NULL,
    gender     NVARCHAR(10) NULL,
    address    NVARCHAR(255) NULL
);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'uq_patient_user' AND object_id = OBJECT_ID(N'dbo.PATIENT'))
    CREATE UNIQUE INDEX uq_patient_user ON dbo.PATIENT(user_id) WHERE user_id IS NOT NULL;
GO

IF OBJECT_ID(N'dbo.DOCTOR', N'U') IS NULL
CREATE TABLE dbo.DOCTOR (
    doctor_id        INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_doctor PRIMARY KEY,
    user_id          INT NULL CONSTRAINT fk_doctor_user FOREIGN KEY REFERENCES dbo.[USER](user_id),
    specialty_id     INT NOT NULL CONSTRAINT fk_doctor_specialty FOREIGN KEY REFERENCES dbo.SPECIALTY(specialty_id),
    full_name        NVARCHAR(100) NOT NULL,
    dob              DATE NULL,
    gender           NVARCHAR(10) NULL,
    address          NVARCHAR(255) NULL,
    qualification    NVARCHAR(150) NULL,
    experience       INT NULL,
    bio              NVARCHAR(MAX) NULL,
    avatar           NVARCHAR(255) NULL,
    consultation_fee DECIMAL(12,0) NOT NULL CONSTRAINT df_doctor_fee DEFAULT 0,
    is_active        BIT NOT NULL CONSTRAINT df_doctor_active DEFAULT 1,
    CONSTRAINT chk_doctor_fee CHECK (consultation_fee >= 0),
    CONSTRAINT chk_doctor_experience CHECK (experience IS NULL OR experience >= 0)
);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'uq_doctor_user' AND object_id = OBJECT_ID(N'dbo.DOCTOR'))
    CREATE UNIQUE INDEX uq_doctor_user ON dbo.DOCTOR(user_id) WHERE user_id IS NOT NULL;
GO

IF OBJECT_ID(N'dbo.SERVICE', N'U') IS NULL
CREATE TABLE dbo.SERVICE (
    service_id  INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_service PRIMARY KEY,
    name        NVARCHAR(100) NOT NULL CONSTRAINT uq_service_name UNIQUE,
    description NVARCHAR(255) NULL,
    price       DECIMAL(12,0) NOT NULL,
    is_active   BIT NOT NULL CONSTRAINT df_service_active DEFAULT 1,
    CONSTRAINT chk_service_price CHECK (price > 0)
);
GO

IF OBJECT_ID(N'dbo.SCHEDULE', N'U') IS NULL
CREATE TABLE dbo.SCHEDULE (
    schedule_id  INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_schedule PRIMARY KEY,
    doctor_id    INT NOT NULL CONSTRAINT fk_schedule_doctor FOREIGN KEY REFERENCES dbo.DOCTOR(doctor_id),
    work_date    DATE NOT NULL,
    start_time   TIME(0) NOT NULL,
    end_time     TIME(0) NOT NULL,
    max_patients INT NOT NULL CONSTRAINT df_schedule_max DEFAULT 1,
    CONSTRAINT uq_schedule_slot UNIQUE (doctor_id, work_date, start_time),
    CONSTRAINT chk_schedule_max CHECK (max_patients >= 1),
    CONSTRAINT chk_schedule_time CHECK (start_time < end_time)
);
GO

IF OBJECT_ID(N'dbo.APPOINTMENT', N'U') IS NULL
CREATE TABLE dbo.APPOINTMENT (
    appointment_id INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_appointment PRIMARY KEY,
    patient_id     INT NOT NULL CONSTRAINT fk_appointment_patient FOREIGN KEY REFERENCES dbo.PATIENT(patient_id),
    schedule_id    INT NOT NULL CONSTRAINT fk_appointment_schedule FOREIGN KEY REFERENCES dbo.SCHEDULE(schedule_id),
    reason         NVARCHAR(500) NULL,
    status         NVARCHAR(20) NOT NULL CONSTRAINT df_appointment_status DEFAULT N'Đã xác nhận',
    est_cost       DECIMAL(12,0) NOT NULL CONSTRAINT df_appointment_cost DEFAULT 0,
    note           NVARCHAR(500) NULL,
    CONSTRAINT chk_appointment_status CHECK (status IN (N'Đã xác nhận', N'Đang khám', N'Hoàn thành', N'Đã hủy'))
);
GO

IF OBJECT_ID(N'dbo.APPOINTMENT_SERVICE', N'U') IS NULL
CREATE TABLE dbo.APPOINTMENT_SERVICE (
    id             INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_appointment_service PRIMARY KEY,
    appointment_id INT NOT NULL CONSTRAINT fk_aps_appointment FOREIGN KEY REFERENCES dbo.APPOINTMENT(appointment_id),
    service_id     INT NOT NULL CONSTRAINT fk_aps_service FOREIGN KEY REFERENCES dbo.SERVICE(service_id),
    unit_price     DECIMAL(12,0) NOT NULL
);
GO

IF OBJECT_ID(N'dbo.APPOINTMENT_HISTORY', N'U') IS NULL
CREATE TABLE dbo.APPOINTMENT_HISTORY (
    history_id     INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_appointment_history PRIMARY KEY,
    appointment_id INT NOT NULL CONSTRAINT fk_history_appointment FOREIGN KEY REFERENCES dbo.APPOINTMENT(appointment_id),
    changed_id     INT NOT NULL CONSTRAINT fk_history_user FOREIGN KEY REFERENCES dbo.[USER](user_id),
    old_status     NVARCHAR(20) NULL,
    new_status     NVARCHAR(20) NOT NULL,
    reason         NVARCHAR(1000) NULL,
    changed_at     DATETIME2(0) NOT NULL CONSTRAINT df_history_at DEFAULT SYSDATETIME()
);
GO

IF OBJECT_ID(N'dbo.MEDICAL_RECORD', N'U') IS NULL
CREATE TABLE dbo.MEDICAL_RECORD (
    record_id      INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_medical_record PRIMARY KEY,
    appointment_id INT NOT NULL,
    symptoms       NVARCHAR(MAX) NULL,
    vital_signs    NVARCHAR(MAX) NULL,
    clinical_note  NVARCHAR(MAX) NULL,
    diagnosis      NVARCHAR(MAX) NULL,
    treatment_plan NVARCHAR(MAX) NULL,
    lab_results    NVARCHAR(MAX) NULL,
    CONSTRAINT uq_record_appointment UNIQUE (appointment_id),
    CONSTRAINT fk_record_appointment FOREIGN KEY (appointment_id) REFERENCES dbo.APPOINTMENT(appointment_id)
);
GO

IF OBJECT_ID(N'dbo.MEDICINE', N'U') IS NULL
CREATE TABLE dbo.MEDICINE (
    medicine_id INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_medicine PRIMARY KEY,
    name        NVARCHAR(100) NOT NULL,
    active_ing  NVARCHAR(150) NULL,
    unit        NVARCHAR(30) NULL,
    price       DECIMAL(12,0) NOT NULL,
    instruction NVARCHAR(255) NULL,
    is_active   BIT NOT NULL CONSTRAINT df_medicine_active DEFAULT 1,
    CONSTRAINT chk_medicine_price CHECK (price > 0)
);
GO

IF OBJECT_ID(N'dbo.PRESCRIPTION', N'U') IS NULL
CREATE TABLE dbo.PRESCRIPTION (
    prescription_id INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_prescription PRIMARY KEY,
    record_id       INT NOT NULL,
    presc_date      DATE NOT NULL,
    note            NVARCHAR(500) NULL,
    CONSTRAINT uq_prescription_record UNIQUE (record_id),
    CONSTRAINT fk_prescription_record FOREIGN KEY (record_id) REFERENCES dbo.MEDICAL_RECORD(record_id)
);
GO

IF OBJECT_ID(N'dbo.PRESCRIPTION_DETAIL', N'U') IS NULL
CREATE TABLE dbo.PRESCRIPTION_DETAIL (
    detail_id       INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_prescription_detail PRIMARY KEY,
    prescription_id INT NOT NULL CONSTRAINT fk_detail_prescription FOREIGN KEY REFERENCES dbo.PRESCRIPTION(prescription_id),
    medicine_id     INT NOT NULL CONSTRAINT fk_detail_medicine FOREIGN KEY REFERENCES dbo.MEDICINE(medicine_id),
    quantity        INT NOT NULL,
    unit            NVARCHAR(30) NULL,
    dosage          NVARCHAR(150) NULL,
    instruction     NVARCHAR(255) NULL,
    CONSTRAINT chk_detail_quantity CHECK (quantity > 0)
);
GO

-- Cấu hình mặc định (chỉ thêm khóa chưa có)
INSERT INTO dbo.SYSTEM_CONFIG (config_key, config_value, description)
SELECT v.k, v.val, v.d
FROM (VALUES
    (N'cancel_min_hours',          N'2',     N'Số giờ tối thiểu trước giờ khám được phép hủy lịch'),
    (N'reschedule_min_hours',      N'2',     N'Số giờ tối thiểu trước giờ khám được phép dời lịch'),
    (N'password_min_length',       N'8',     N'Độ dài tối thiểu của mật khẩu'),
    (N'work_open_time',            N'08:00', N'Giờ mở cửa phòng khám'),
    (N'work_close_time',           N'17:00', N'Giờ đóng cửa phòng khám'),
    (N'min_slot_minutes',          N'30',    N'Thời lượng tối thiểu của một ca khám (phút)'),
    (N'schedule_min_advance_days', N'0',     N'Số ngày tối thiểu phải đăng ký ca làm việc trước ngày làm việc'),
    (N'max_patients_per_slot',     N'10',    N'Số bệnh nhân tối đa cho phép của một ca khám')
) AS v(k, val, d)
WHERE NOT EXISTS (SELECT 1 FROM dbo.SYSTEM_CONFIG c WHERE c.config_key = v.k);
GO

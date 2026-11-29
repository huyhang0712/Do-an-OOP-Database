# ClinicBooking - Hệ thống đặt lịch khám bệnh cho phòng khám tư nhân

Java 11+ · Java Swing · JDBC · **Microsoft SQL Server** · MVC + DAO. Ba phân hệ: Bệnh nhân, Bác sĩ, Quản trị viên.

> Đã lược bỏ: in/xuất PDF đơn thuốc, FAQ và liên hệ, thông báo thay đổi lịch, quên mật khẩu bằng OTP, email/SMS.
> Phần SQL Server **chưa được chạy thử trên SQL Server thật** (xem `docs/BAO_CAO_CHUYEN_SQLSERVER.md`).

## CÁCH CHẠY NHANH (3 bước)

**Bước 1. Cài SQL Server và bật TCP/IP cổng 1433** (làm một lần, xem mục 1 bên dưới).
**Bước 2. Bấm đúp `chay.bat`** trong thư mục dự án. Lần đầu cần Internet để tải file DLL cho Windows Authentication.
**Bước 3.** Ứng dụng tự kiểm tra kết nối. Nếu chưa có database, hộp thoại **"Cấu hình kết nối SQL Server"** hiện ra:
1. Giữ mặc định (`localhost`, cổng `1433`, *Windows Authentication*), bấm **Kiểm tra kết nối**.
2. Khi báo "chưa có database", bấm **Tạo database & nạp dữ liệu mẫu** (tick ô "dữ liệu demo lớn" nếu muốn nhiều dữ liệu).
3. Bấm **Lưu & tiếp tục** → màn hình đăng nhập. Không cần mở SSMS, không cần sửa file nào.

Cấu hình được lưu tại `%USERPROFILE%\.clinicbooking\db.properties` (ngoài thư mục dự án). Đổi lại bất cứ lúc nào bằng nút
**"Cấu hình kết nối"** ở màn hình đăng nhập.

### Tài khoản demo
| Vai trò | Đăng nhập | Mật khẩu |
|---|---|---|
| Quản trị viên | `admin@clinic.vn` | `Admin@123` |
| Bác sĩ | `bs.nguyen@clinic.vn`, `bs.tran@clinic.vn`, `bs.le@clinic.vn`, `bs.pham@clinic.vn` | `Doctor@123` |
| Bệnh nhân | `0911000001`, `0911000002`, `0911000003` | `Patient@123` |
(Nạp "dữ liệu demo lớn" thêm 6 bác sĩ `bs.vo/dang/bui/ngo/huynh/do@clinic.vn` và bệnh nhân đến `0911000020`.)

## 1. Chuẩn bị SQL Server (một lần)
1. Cài **SQL Server** (bản Express miễn phí là đủ). SSMS không bắt buộc.
2. Mở **SQL Server Configuration Manager** (Start → gõ tên; hoặc Windows+R: `SQLServerManager16.msc` cho 2022, `15` cho 2019, `14` cho 2017, `13` cho 2016).
3. *SQL Server Network Configuration → Protocols for MSSQLSERVER* (bản Express: *SQLEXPRESS*) → chuột phải **TCP/IP → Enable**.
4. Nhấp đúp **TCP/IP → tab IP Addresses**, kéo xuống **IPAll**: xóa ô *TCP Dynamic Ports*, nhập `1433` vào *TCP Port* → OK.
5. *SQL Server Services* → chuột phải **SQL Server (...) → Restart**.
6. Kiểm tra: PowerShell `Test-NetConnection localhost -Port 1433` phải báo `TcpTestSucceeded : True`.

## 2. Windows Authentication hay tài khoản SQL?
- **Windows Authentication** (mặc định): dùng tài khoản Windows đang đăng nhập; cần file DLL. `chay.bat` tự tải DLL từ trang chính thức của
  Microsoft (`github.com/microsoft/mssql-jdbc`, gói `mssql-jdbc_auth.zip`) vào `lib\auth` ở lần đầu. Tài khoản Windows của bạn cần quyền tạo database (thường có sẵn nếu bạn là người cài SQL Server).
- **SQL Server Authentication**: chọn trong hộp thoại, nhập tên đăng nhập + mật khẩu (ví dụ `sa`). Không cần DLL. Cần bật chế độ
  *SQL Server and Windows Authentication mode* (SSMS → Properties của server → Security → Restart dịch vụ).

## 3. Chạy trong IntelliJ (thay cho chay.bat)
1. File → Open thư mục dự án; tab Maven → *Reload All Maven Projects* (cần Internet để tải driver).
2. Nếu dùng Windows Authentication: thêm VM option cho cấu hình chạy `-Djava.library.path=lib\auth` (sau khi `chay.bat` đã tải DLL một lần) hoặc dùng SQL Authentication.
3. Build → Rebuild Project → chạy `com.clinic.Main`.
Sửa mã nguồn xong muốn chạy bằng `chay.bat`: bấm đúp **`dong_goi.bat`** (tạo lại `lib\ClinicBooking.jar`, không cần Maven).

## 4. Cách thủ công bằng SSMS (không bắt buộc)
Mở và chạy lần lượt trong `sql\`: `01_schema.sql` → `03_seed.sql` → (tùy chọn) `04_seed_mo_rong.sql`; `02_tao_login.sql` chỉ khi muốn tạo
tài khoản SQL `clinic_app` / `Clinic@12345`. Các file có BOM UTF-8; nếu chữ Việt lỗi, mở bằng *Open With → Unicode (UTF-8 with signature)*.
`tests\kiem_tra_sqlserver.sql` giúp kiểm tra nhanh database.

## 5. Luồng demo Admin → Bác sĩ → Bệnh nhân
1. **Admin**: *Quản lý chuyên khoa / dịch vụ / thuốc* thêm dữ liệu → *Quản lý bác sĩ → Thêm bác sĩ*. Để trống mật khẩu: hệ thống sinh ngẫu nhiên và hiện **một lần** trên màn hình (không gửi email).
2. **Bác sĩ mới** đăng nhập → *Lịch làm việc* → thêm ca trong giờ mở cửa.
3. **Bệnh nhân** → *Đặt lịch khám* → chọn chuyên khoa/bác sĩ/ca/dịch vụ → xác nhận.
4. **Bác sĩ** → *Danh sách bệnh nhân* → đúng ngày khám bấm *Bắt đầu khám* (sớm nhất 30 phút trước giờ ca) → *Phiếu khám* → *Kê đơn thuốc* → *Hoàn thành*. Dữ liệu demo lớn có sẵn "ca demo hôm nay".
5. **Bệnh nhân** → *Lịch sử khám & đơn thuốc*. **Admin** → *Thống kê*, *Quản lý tài khoản* (khóa, đặt lại mật khẩu, phân quyền).
Quên mật khẩu: nhờ Admin *Quản lý tài khoản → Đặt lại mật khẩu* (mật khẩu mới hiện một lần trên màn hình).

## 6. Lỗi thường gặp
| Thông báo trong hộp thoại | Cách xử lý |
|---|---|
| "Không kết nối được tới localhost:1433 ..." | Làm lại mục 1 (TCP/IP, cổng 1433, Restart dịch vụ); kiểm tra `services.msc` |
| "Đăng nhập Windows Authentication cần file DLL ..." | Chạy bằng `chay.bat` (tải DLL lần đầu, cần Internet) hoặc chọn SQL Server Authentication |
| "Tài khoản Windows hiện tại chưa được phép đăng nhập" | Dùng tài khoản đã cài SQL Server, hoặc chọn SQL Authentication |
| "Sai tên đăng nhập hoặc mật khẩu SQL..." | Kiểm tra lại; bật chế độ hỗn hợp và Restart dịch vụ |
| "Không đủ quyền tạo database" | Dùng tài khoản quản trị, hoặc chạy `sql\01_schema.sql` trong SSMS |
| "Thiếu thư viện kết nối SQL Server" | Chạy bằng `chay.bat` (đã kèm `lib\mssql-jdbc-12.8.1.jre11.jar`) |
| Muốn nhập lại cấu hình | Nút "Cấu hình kết nối" ở màn đăng nhập, hoặc xóa `%USERPROFILE%\.clinicbooking\db.properties` |

## 7. Ghi chú giấy phép
`lib\mssql-jdbc-12.8.1.jre11.jar` là Microsoft JDBC Driver for SQL Server (giấy phép MIT). File DLL xác thực Windows **không** kèm sẵn
mà được tải từ trang chính thức của Microsoft theo điều khoản của họ.

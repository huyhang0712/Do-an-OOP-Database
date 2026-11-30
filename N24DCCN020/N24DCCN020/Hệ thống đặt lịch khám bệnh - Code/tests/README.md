# Kiểm thử (ngoài Maven build)

**Chưa có kiểm thử nào chạy trên SQL Server thật.**

- `com/clinic/DungChung/service/SetupTests.java`: kiểm tra cấu hình kết nối, tách script, kiểm tra trạng thái, khởi tạo database (kết nối giả) và lời giải thích lỗi. Chạy:
  `javac -cp <classes> -d out tests/com/clinic/DungChung/service/SetupTests.java` rồi
  `java -cp out;<classes>;lib\mssql-jdbc-12.8.1.jre11.jar com.clinic.DungChung.service.SetupTests` (thêm driver để thử lỗi kết nối thật).
- `kiem_tra_cu_phap_tsql.py`: kiểm tra cú pháp T-SQL (thư viện `sqlglot`) cho script và SQL trong Java.
- `T5.java`, `T6.java`, `G2.java`, `TsqlShimDriver.java`, `run_logic_tests.sh`: bộ test nghiệp vụ đợt 1 (cần MariaDB + lớp dịch tạm, chỉ để tham khảo).
- `kiem_tra_sqlserver.sql`: chạy trong SSMS để kiểm tra database sau khi nạp dữ liệu.

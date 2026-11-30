package com.clinic.DungChung.util;

import java.util.Locale;

/** Biến lỗi kết nối kỹ thuật của SQL Server thành lời hướng dẫn tiếng Việt dễ hiểu. */
public final class ConnectionDiagnostics {
    private ConnectionDiagnostics() {
    }

    /** Dòng đầu tiên của thông báo lỗi gốc (bỏ phần ClientConnectionId dài dòng). */
    public static String firstLine(Throwable t) {
        String m = root(t);
        int i = m.indexOf('\n');
        if (i > 0) {
            m = m.substring(0, i);
        }
        int c = m.indexOf("ClientConnectionId");
        if (c > 0) {
            m = m.substring(0, c).trim();
        }
        return m.length() > 220 ? m.substring(0, 220) + "..." : m;
    }

    /** Giải thích lỗi + gợi ý xử lý, kèm một dòng chi tiết kỹ thuật. */
    public static String explain(Throwable t, DbSettings s) {
        String all = allMessages(t).toLowerCase(Locale.ROOT);
        String server = s == null ? "máy chủ" : s.describeServer();
        String advice;
        if (all.contains("no suitable driver")) {
            advice = "Thiếu thư viện kết nối SQL Server (mssql-jdbc). Hãy chạy ứng dụng bằng file chay.bat "
                    + "(đã kèm sẵn thư viện trong thư mục lib), hoặc trong IntelliJ bấm Reload All Maven Projects rồi Rebuild Project.";
        } else if (all.contains("integrated authentication") || all.contains("mssql-jdbc_auth")
                || all.contains("unsatisfiedlinkerror") || all.contains("java.library.path")) {
            advice = "Đăng nhập Windows Authentication cần file DLL mssql-jdbc_auth-12.8.1.x64.dll. "
                    + "Chạy bằng chay.bat (tự tải DLL từ trang chính thức của Microsoft vào lib\\auth ở lần đầu, cần Internet) "
                    + "hoặc tự chép file DLL vào thư mục bin của JDK. "
                    + "Cách nhanh hơn: chọn kiểu đăng nhập \"SQL Server Authentication\" và dùng tài khoản SQL.";
        } else if (all.contains("login failed for user")) {
            advice = s != null && s.auth == DbSettings.Auth.WINDOWS
                    ? "Tài khoản Windows hiện tại chưa được phép đăng nhập SQL Server. Mở SSMS bằng tài khoản quản trị "
                    + "và thêm login cho tài khoản này, hoặc chọn kiểu đăng nhập SQL Server."
                    : "Sai tên đăng nhập hoặc mật khẩu SQL, hoặc SQL Server chưa bật chế độ "
                    + "\"SQL Server and Windows Authentication mode\" (cần Restart dịch vụ sau khi bật).";
        } else if (all.contains("cannot open database")) {
            advice = "Chưa có database " + DbSettings.DATABASE + ". Bấm \"Tạo database & nạp dữ liệu mẫu\".";
        } else if (all.contains("permission") && all.contains("denied")) {
            advice = "Tài khoản này không đủ quyền tạo database. Dùng Windows Authentication bằng tài khoản quản trị, "
                    + "hoặc nhờ người quản trị chạy sql\\01_schema.sql trong SSMS.";
        } else if (all.contains("unknownhost") || all.contains("unknown host") || all.contains("no such host")) {
            advice = "Không tìm thấy máy chủ \"" + (s == null ? "" : s.host) + "\". Kiểm tra lại tên máy chủ (thường là localhost).";
        } else if (all.contains("pkix") || all.contains("certificate")) {
            advice = "Lỗi chứng chỉ bảo mật của SQL Server. Cấu hình của ứng dụng đã bật trustServerCertificate; "
                    + "nếu vẫn lỗi hãy gửi nguyên văn thông báo bên dưới.";
        } else if (all.contains("instance") && (all.contains("named") || all.contains("not found"))) {
            advice = "Không tìm thấy instance SQL Server. Bật dịch vụ \"SQL Server Browser\" hoặc nhập cổng 1433 thay cho tên instance.";
        } else if (all.contains("tcp/ip") || all.contains("connection refused") || all.contains("timed out")
                || all.contains("has failed") || all.contains("connect timed out") || all.contains("connection reset")) {
            advice = "Không kết nối được tới " + server + ". Kiểm tra: (1) dịch vụ SQL Server đang chạy (services.msc), "
                    + "(2) đã bật TCP/IP và đặt cổng 1433 trong SQL Server Configuration Manager rồi Restart dịch vụ, "
                    + "(3) tường lửa không chặn cổng.";
        } else {
            advice = "Không kết nối được SQL Server. Xem chi tiết kỹ thuật bên dưới và đối chiếu mục \"Lỗi thường gặp\" trong README.";
        }
        return advice + "\nChi tiết kỹ thuật: " + firstLine(t);
    }

    private static String root(Throwable t) {
        Throwable cur = t;
        String last = String.valueOf(t == null ? "" : t.getMessage());
        while (cur != null) {
            if (cur.getMessage() != null && !cur.getMessage().trim().isEmpty()) {
                last = cur.getMessage();
            }
            if (cur.getCause() == cur) {
                break;
            }
            cur = cur.getCause();
        }
        // ưu tiên thông báo của SQLException đầu tiên nếu thông báo gốc là mã lỗi ngắn
        if (t != null && t.getMessage() != null && last.length() < 12) {
            return t.getMessage();
        }
        return last == null ? "" : last;
    }

    private static String allMessages(Throwable t) {
        StringBuilder sb = new StringBuilder();
        Throwable cur = t;
        int guard = 0;
        while (cur != null && guard++ < 12) {
            sb.append(cur.getClass().getSimpleName()).append(' ').append(cur.getMessage()).append('\n');
            if (cur.getCause() == cur) {
                break;
            }
            cur = cur.getCause();
        }
        return sb.toString();
    }
}

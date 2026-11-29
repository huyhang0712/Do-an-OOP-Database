package com.clinic.DungChung.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Cấu hình kết nối SQL Server. Thứ tự đọc: (1) file người dùng {@code ~/.clinicbooking/db.properties} (do hộp thoại
 * "Cấu hình kết nối" ghi), (2) file mặc định {@code db.properties} trong ứng dụng. Mật khẩu (nếu dùng tài khoản SQL)
 * được lưu dạng chữ thường trong thư mục người dùng, ngoài thư mục dự án.
 */
public final class DbSettings {
    /** Tên database cố định mà các script SQL tạo ra. */
    public static final String DATABASE = "clinic_db";

    /** Kiểu đăng nhập SQL Server. */
    public enum Auth { WINDOWS, SQL }

    private static final String DEFAULT_RESOURCE = "db.properties";

    public String host = "localhost";
    public String port = "1433";
    public String instance = "";
    public Auth auth = Auth.WINDOWS;
    public String user = "";
    public String password = "";
    /** Chỉ dùng khi file cấu hình kiểu cũ có sẵn db.url (tương thích). */
    private String rawUrl;

    /** Đường dẫn file cấu hình của người dùng (có thể đổi bằng -Dclinic.db.config=...). */
    public static Path userConfigFile() {
        String override = System.getProperty("clinic.db.config");
        if (override != null && !override.trim().isEmpty()) {
            return Paths.get(override);
        }
        return Paths.get(System.getProperty("user.home"), ".clinicbooking", "db.properties");
    }

    /** Nạp cấu hình hiện hành (file người dùng nếu có, ngược lại file mặc định trong ứng dụng). */
    public static DbSettings load() {
        Path file = userConfigFile();
        try {
            if (Files.isRegularFile(file)) {
                try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    return fromProperties(read(r));
                }
            }
        } catch (IOException | RuntimeException e) {
            java.util.logging.Logger.getLogger(DbSettings.class.getName())
                    .warning("Không đọc được " + file + ", dùng cấu hình mặc định: " + e.getMessage());
        }
        try (InputStream in = DbSettings.class.getClassLoader().getResourceAsStream(DEFAULT_RESOURCE)) {
            if (in != null) {
                try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    return fromProperties(read(r));
                }
            }
        } catch (IOException e) {
            java.util.logging.Logger.getLogger(DbSettings.class.getName())
                    .warning("Không đọc được cấu hình mặc định: " + e.getMessage());
        }
        return new DbSettings();
    }

    private static Properties read(Reader r) throws IOException {
        Properties p = new Properties();
        p.load(r);
        return p;
    }

    private static DbSettings fromProperties(Properties p) {
        DbSettings s = new DbSettings();
        s.host = value(p, "db.host", s.host);
        // cổng có thể để trống có chủ đích (khi dùng tên instance) nên chỉ lấy mặc định khi khóa không tồn tại
        s.port = p.containsKey("db.port") ? p.getProperty("db.port").trim() : s.port;
        s.instance = value(p, "db.instance", "");
        s.auth = "SQL".equalsIgnoreCase(value(p, "db.auth", "WINDOWS")) ? Auth.SQL : Auth.WINDOWS;
        s.user = value(p, "db.user", "");
        s.password = p.getProperty("db.password", "");
        String url = p.getProperty("db.url");
        if (url != null && !url.trim().isEmpty()) {
            s.rawUrl = url.trim();
        }
        return s;
    }

    private static String value(Properties p, String key, String def) {
        String v = p.getProperty(key);
        return v == null || v.trim().isEmpty() ? def : v.trim();
    }

    /** Ghi cấu hình vào file của người dùng (tạo thư mục nếu cần). */
    public void save() throws IOException {
        Path file = userConfigFile();
        Path dir = file.getParent();
        if (dir != null) {
            Files.createDirectories(dir);
        }
        Properties p = new Properties();
        p.setProperty("db.host", nz(host).trim());
        p.setProperty("db.port", nz(port).trim());
        p.setProperty("db.instance", nz(instance).trim());
        p.setProperty("db.auth", auth.name());
        p.setProperty("db.user", nz(user).trim());
        p.setProperty("db.password", nz(password));
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            p.store(w, "ClinicBooking - cau hinh ket noi SQL Server (do ung dung tao)");
        }
    }

    /** Kiểm tra dữ liệu nhập; trả về thông báo lỗi hoặc null nếu hợp lệ. */
    public String validate() {
        if (nz(host).trim().isEmpty()) {
            return "Vui lòng nhập tên máy chủ (ví dụ localhost).";
        }
        String pt = nz(port).trim();
        if (!pt.isEmpty()) {
            try {
                int n = Integer.parseInt(pt);
                if (n < 1 || n > 65535) {
                    return "Cổng phải từ 1 đến 65535 (mặc định 1433).";
                }
            } catch (NumberFormatException e) {
                return "Cổng phải là số (mặc định 1433).";
            }
        } else if (nz(instance).trim().isEmpty()) {
            return "Vui lòng nhập cổng (1433) hoặc tên instance (ví dụ SQLEXPRESS).";
        }
        if (auth == Auth.SQL && nz(user).trim().isEmpty()) {
            return "Đăng nhập kiểu SQL Server cần nhập tên đăng nhập.";
        }
        return null;
    }

    /**
     * URL JDBC tới database chỉ định. Nếu có cổng thì dùng cổng (bỏ qua tên instance); chỉ khi để trống cổng mới dùng
     * tên instance (khi đó cần bật dịch vụ SQL Server Browser).
     */
    public String buildUrl(String database) {
        if (rawUrl != null) {
            return rawUrl.matches("(?i).*databaseName=[^;]*.*")
                    ? rawUrl.replaceAll("(?i)databaseName=[^;]*", "databaseName=" + database)
                    : rawUrl + ";databaseName=" + database;
        }
        StringBuilder sb = new StringBuilder("jdbc:sqlserver://").append(nz(host).trim());
        boolean hasPort = !nz(port).trim().isEmpty();
        if (hasPort) {
            sb.append(':').append(port.trim());
        } else if (!nz(instance).trim().isEmpty()) {
            sb.append(";instanceName=").append(instance.trim());
        }
        sb.append(";databaseName=").append(database)
                .append(";encrypt=true;trustServerCertificate=true;sendTimeAsDatetime=false;loginTimeout=5");
        if (auth == Auth.WINDOWS) {
            sb.append(";integratedSecurity=true");
        }
        return sb.toString();
    }

    /** Thuộc tính user/password truyền riêng (không đưa vào URL để ký tự đặc biệt trong mật khẩu không gây lỗi). */
    public Properties connectionProperties() {
        Properties p = new Properties();
        boolean useCredentials = auth == Auth.SQL || (rawUrl != null && !nz(user).trim().isEmpty());
        if (useCredentials) {
            p.setProperty("user", nz(user).trim());
            p.setProperty("password", nz(password));
        }
        return p;
    }

    public String describeServer() {
        String pt = nz(port).trim();
        return nz(host).trim() + (pt.isEmpty() ? (nz(instance).trim().isEmpty() ? "" : "\\" + instance.trim()) : ":" + pt);
    }

    public DbSettings copy() {
        DbSettings c = new DbSettings();
        c.host = host;
        c.port = port;
        c.instance = instance;
        c.auth = auth;
        c.user = user;
        c.password = password;
        c.rawUrl = rawUrl;
        return c;
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}

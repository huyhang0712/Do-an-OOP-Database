package com.clinic.DungChung.service;

import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.util.ConnectionDiagnostics;
import com.clinic.DungChung.util.DBConnection;
import com.clinic.DungChung.util.DbSettings;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Kiểm tra kết nối SQL Server và tự tạo database + nạp dữ liệu mẫu bằng chính các script trong thư mục {@code sql/}
 * (đã đóng gói trong ứng dụng, cũng chạy được bằng SSMS). Các script an toàn khi chạy lại.
 */
public class DatabaseSetupService {
    /** Tình trạng database. */
    public enum State { CANNOT_CONNECT, NEEDS_INIT, READY }

    /** Kết quả kiểm tra kèm lời giải thích hiển thị cho người dùng. */
    public static final class Status {
        public final State state;
        public final String message;

        Status(State state, String message) {
            this.state = state;
            this.message = message;
        }
    }

    /** Lỗi khi tạo database; thông điệp hiển thị trực tiếp cho người dùng. */
    public static class SetupException extends ServiceException {
        private static final long serialVersionUID = 1L;

        public SetupException(String message) {
            super(message);
        }

        public SetupException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /** Nguồn kết nối (để kiểm thử mà không cần SQL Server thật). */
    public interface ConnectionFactory {
        Connection open(String database) throws SQLException;
    }

    private static final String[] CORE_TABLES = {"USER", "DOCTOR", "PATIENT", "SCHEDULE", "APPOINTMENT",
            "MEDICAL_RECORD", "PRESCRIPTION", "SYSTEM_CONFIG"};

    // ------------------------------------------------------------------ kiểm tra

    public Status check(DbSettings s) {
        return check(db -> DBConnection.open(s, db), s);
    }

    Status check(ConnectionFactory factory, DbSettings s) {
        boolean exists;
        try (Connection master = factory.open("master");
             PreparedStatement ps = master.prepareStatement("SELECT DB_ID(?)")) {
            ps.setString(1, DbSettings.DATABASE);
            try (ResultSet rs = ps.executeQuery()) {
                exists = rs.next() && rs.getObject(1) != null;
            }
        } catch (SQLException | RuntimeException e) {
            return new Status(State.CANNOT_CONNECT, ConnectionDiagnostics.explain(e, s));
        }
        if (!exists) {
            return new Status(State.NEEDS_INIT, "Đã kết nối được SQL Server (" + s.describeServer() + ") nhưng chưa có database \""
                    + DbSettings.DATABASE + "\". Bấm \"Tạo database & nạp dữ liệu mẫu\".");
        }
        try (Connection c = factory.open(DbSettings.DATABASE)) {
            int tables = scalar(c, "SELECT COUNT(*) FROM sys.tables WHERE name IN (" + quotedList(CORE_TABLES) + ")");
            if (tables < CORE_TABLES.length) {
                return new Status(State.NEEDS_INIT, "Database \"" + DbSettings.DATABASE + "\" có nhưng chưa đủ bảng ("
                        + tables + "/" + CORE_TABLES.length + "). Bấm \"Tạo database & nạp dữ liệu mẫu\" để bổ sung.");
            }
            int users = scalar(c, "SELECT COUNT(*) FROM dbo.[USER]");
            if (users == 0) {
                return new Status(State.NEEDS_INIT, "Database đã có bảng nhưng chưa có dữ liệu. "
                        + "Bấm \"Tạo database & nạp dữ liệu mẫu\" để có tài khoản demo.");
            }
            return new Status(State.READY, "Kết nối thành công tới " + s.describeServer() + ", database \""
                    + DbSettings.DATABASE + "\" sẵn sàng (" + users + " tài khoản).");
        } catch (SQLException | RuntimeException e) {
            return new Status(State.CANNOT_CONNECT, ConnectionDiagnostics.explain(e, s));
        }
    }

    // ------------------------------------------------------------------ khởi tạo

    /** Tạo database, bảng, ràng buộc và dữ liệu mẫu. @param withBigSeed có nạp thêm 04_seed_mo_rong.sql hay không */
    public void initialize(DbSettings s, boolean withBigSeed, Consumer<String> progress) throws SetupException {
        initialize(db -> DBConnection.open(s, db), s, withBigSeed, progress);
    }

    void initialize(ConnectionFactory factory, DbSettings s, boolean withBigSeed, Consumer<String> progress)
            throws SetupException {
        List<String> names = new ArrayList<>();
        names.add("01_schema.sql");
        names.add("03_seed.sql");
        if (withBigSeed) {
            names.add("04_seed_mo_rong.sql");
        }
        List<List<String>> scripts = new ArrayList<>();
        int total = 0;
        for (String n : names) {
            List<String> batches = splitBatches(readScript(n));
            scripts.add(batches);
            total += batches.size();
        }
        try (Connection c = factory.open("master"); Statement st = c.createStatement()) {
            int done = 0;
            for (int i = 0; i < names.size(); i++) {
                List<String> batches = scripts.get(i);
                for (int b = 0; b < batches.size(); b++) {
                    done++;
                    say(progress, "Đang chạy " + names.get(i) + " (" + done + "/" + total + ")...");
                    String sql = batches.get(b);
                    try {
                        st.execute(sql);
                    } catch (SQLException e) {
                        throw new SetupException("Lỗi khi chạy " + names.get(i) + " (lô " + (b + 1) + "/" + batches.size() + "):\n"
                                + ConnectionDiagnostics.explain(e, s) + "\nĐoạn lệnh lỗi: " + preview(sql), e);
                    }
                }
            }
            say(progress, "Hoàn tất tạo database và nạp dữ liệu.");
        } catch (SQLException | RuntimeException e) {
            throw new SetupException("Không thể bắt đầu tạo database:\n" + ConnectionDiagnostics.explain(e, s), e);
        }
    }

    // ------------------------------------------------------------------ tiện ích

    /** Tách script T-SQL theo dòng chỉ có chữ GO (JDBC không hiểu GO). Bỏ các lô rỗng. */
    static List<String> splitBatches(String script) {
        List<String> batches = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        String text = script.startsWith("\uFEFF") ? script.substring(1) : script;
        for (String line : text.split("\r?\n", -1)) {
            if (line.trim().equalsIgnoreCase("GO")) {
                addBatch(batches, cur);
                cur = new StringBuilder();
            } else {
                cur.append(line).append('\n');
            }
        }
        addBatch(batches, cur);
        return batches;
    }

    private static void addBatch(List<String> batches, StringBuilder cur) {
        String b = cur.toString().trim();
        if (!b.isEmpty()) {
            batches.add(b);
        }
    }

    /** Đọc script từ classpath (/sql/...) hoặc từ thư mục sql\ cạnh nơi chạy. */
    static String readScript(String name) throws SetupException {
        try (InputStream in = DatabaseSetupService.class.getResourceAsStream("/sql/" + name)) {
            if (in != null) {
                return new String(readAll(in), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            throw new SetupException("Không đọc được script " + name + ": " + e.getMessage(), e);
        }
        Path file = Paths.get(System.getProperty("user.dir"), "sql", name);
        try {
            if (Files.isRegularFile(file)) {
                return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            throw new SetupException("Không đọc được script " + file + ": " + e.getMessage(), e);
        }
        throw new SetupException("Không tìm thấy script " + name + " (cần thư mục sql cạnh ứng dụng hoặc trong file .jar).");
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) {
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    private static int scalar(Connection c, String sql) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static String quotedList(String[] names) {
        StringBuilder sb = new StringBuilder();
        for (String n : names) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append("N'").append(n).append('\'');
        }
        return sb.toString();
    }

    private static String preview(String sql) {
        String one = sql.replaceAll("\\s+", " ");
        return one.length() > 160 ? one.substring(0, 160) + "..." : one;
    }

    private static void say(Consumer<String> progress, String msg) {
        if (progress != null) {
            progress.accept(msg);
        }
    }
}

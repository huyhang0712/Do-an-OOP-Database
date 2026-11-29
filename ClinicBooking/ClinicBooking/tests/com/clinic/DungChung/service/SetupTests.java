package com.clinic.DungChung.service;

import com.clinic.DungChung.exception.DataAccessException;
import com.clinic.DungChung.util.ConnectionDiagnostics;
import com.clinic.DungChung.util.DBConnection;
import com.clinic.DungChung.util.DbSettings;

import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Kiểm thử phần cấu hình kết nối + tạo database (không cần SQL Server thật; có thể chạy kèm driver thật để thử lỗi kết nối). */
public class SetupTests {
    static int pass = 0, fail = 0;

    static void check(String id, String desc, boolean ok) {
        if (ok) pass++; else { fail++; System.out.println("  FAIL [" + id + "] " + desc); }
    }

    // ---------- đối tượng giả cho JDBC
    static final List<String> executed = new ArrayList<>();
    static int failAtExecute = -1;

    static Connection fakeConnection(final String dbName, final Object dbId, final int tables, final int users) {
        return (Connection) Proxy.newProxyInstance(SetupTests.class.getClassLoader(), new Class<?>[]{Connection.class}, (p, m, a) -> {
            switch (m.getName()) {
                case "createStatement":
                    return Proxy.newProxyInstance(SetupTests.class.getClassLoader(), new Class<?>[]{Statement.class}, (sp, sm, sa) -> {
                        if (sm.getName().equals("execute")) {
                            executed.add((String) sa[0]);
                            if (failAtExecute > 0 && executed.size() == failAtExecute) {
                                throw new SQLException("Incorrect syntax near 'x'. ClientConnectionId:abc");
                            }
                            return false;
                        }
                        if (sm.getName().equals("executeQuery")) {
                            String sql = (String) sa[0];
                            return rs(sql.contains("sys.tables") ? tables : users);
                        }
                        return sm.getName().equals("close") ? null : defaultFor(sm.getReturnType());
                    });
                case "prepareStatement":
                    return Proxy.newProxyInstance(SetupTests.class.getClassLoader(), new Class<?>[]{PreparedStatement.class}, (sp, sm, sa) -> {
                        if (sm.getName().equals("executeQuery")) return rs(dbId);
                        return sm.getName().equals("close") || sm.getName().startsWith("set") ? null : defaultFor(sm.getReturnType());
                    });
                case "close":
                    return null;
                default:
                    return defaultFor(m.getReturnType());
            }
        });
    }

    static ResultSet rs(Object value) {
        final boolean[] first = {true};
        return (ResultSet) Proxy.newProxyInstance(SetupTests.class.getClassLoader(), new Class<?>[]{ResultSet.class}, (p, m, a) -> {
            switch (m.getName()) {
                case "next": boolean r = first[0] && true; first[0] = false; return r;
                case "getObject": return value;
                case "getInt": return value instanceof Number ? ((Number) value).intValue() : 0;
                case "close": return null;
                default: return defaultFor(m.getReturnType());
            }
        });
    }

    static Object defaultFor(Class<?> t) {
        if (t == boolean.class) return false;
        if (t == int.class) return 0;
        if (t == long.class) return 0L;
        return null;
    }

    public static void main(String[] args) throws Exception {
        DatabaseSetupService svc = new DatabaseSetupService();
        DbSettings s = new DbSettings();

        // ===== 1. DbSettings: tạo URL
        s.host = "localhost"; s.port = "1433"; s.instance = ""; s.auth = DbSettings.Auth.WINDOWS;
        check("U1", "Windows + cổng: " + s.buildUrl("clinic_db"),
                s.buildUrl("clinic_db").equals("jdbc:sqlserver://localhost:1433;databaseName=clinic_db;encrypt=true;trustServerCertificate=true;sendTimeAsDatetime=false;loginTimeout=5;integratedSecurity=true"));
        check("U2", "Windows không truyền user/password", s.connectionProperties().isEmpty());
        s.auth = DbSettings.Auth.SQL; s.user = "clinic_app"; s.password = "Cl;in=ic@1";
        check("U3", "SQL auth: không có integratedSecurity, user/password truyền riêng (mật khẩu có ; và =)",
                !s.buildUrl("master").contains("integratedSecurity") && s.buildUrl("master").contains("databaseName=master")
                        && "clinic_app".equals(s.connectionProperties().getProperty("user"))
                        && "Cl;in=ic@1".equals(s.connectionProperties().getProperty("password")));
        s.port = ""; s.instance = "SQLEXPRESS";
        check("U4", "Không có cổng -> dùng instanceName", s.buildUrl("clinic_db").startsWith("jdbc:sqlserver://localhost;instanceName=SQLEXPRESS;databaseName=clinic_db"));
        s.port = "1433";
        check("U5", "Có cổng -> bỏ qua instanceName", !s.buildUrl("clinic_db").contains("instanceName"));
        check("U6", "Hợp lệ trả null", s.validate() == null);
        DbSettings bad = new DbSettings(); bad.host = " ";
        check("U7", "Thiếu máy chủ bị báo", bad.validate() != null);
        bad.host = "localhost"; bad.port = "abc";
        check("U8", "Cổng không phải số bị báo", bad.validate() != null && bad.validate().contains("số"));
        bad.port = "70000";
        check("U9", "Cổng > 65535 bị báo", bad.validate() != null);
        bad.port = ""; bad.instance = "";
        check("U10", "Không cổng, không instance bị báo", bad.validate() != null);
        bad.port = "1433"; bad.auth = DbSettings.Auth.SQL; bad.user = "";
        check("U11", "SQL auth thiếu user bị báo", bad.validate() != null);

        // ===== 2. Lưu / nạp cấu hình trong thư mục tạm
        Path tmp = Files.createTempDirectory("clinicdb");
        System.setProperty("clinic.db.config", tmp.resolve("sub").resolve("db.properties").toString());
        DbSettings w = new DbSettings(); w.host = "PC-DEMO"; w.port = ""; w.instance = "SQLEXPRESS"; w.auth = DbSettings.Auth.SQL; w.user = "sa"; w.password = "P@ss;word=1";
        w.save();
        DbSettings r = DbSettings.load();
        check("U12", "Lưu rồi nạp lại giữ nguyên mọi trường (kể cả mật khẩu đặc biệt)",
                "PC-DEMO".equals(r.host) && "".equals(r.port) && "SQLEXPRESS".equals(r.instance) && r.auth == DbSettings.Auth.SQL
                        && "sa".equals(r.user) && "P@ss;word=1".equals(r.password));
        System.setProperty("clinic.db.config", tmp.resolve("khong-co.properties").toString());
        DbSettings d = DbSettings.load();
        check("U13", "Không có file người dùng -> dùng mặc định (localhost:1433, Windows)", "localhost".equals(d.host) && "1433".equals(d.port) && d.auth == DbSettings.Auth.WINDOWS);

        // ===== 3. Tách script
        String[] names = {"01_schema.sql", "03_seed.sql", "04_seed_mo_rong.sql"};
        int total = 0;
        for (String n : names) {
            List<String> b = DatabaseSetupService.splitBatches(DatabaseSetupService.readScript(n));
            boolean clean = !b.isEmpty();
            for (String x : b) clean &= !x.trim().isEmpty() && !x.matches("(?is).*(^|\\n)\\s*GO\\s*(\\n|$).*") && !x.startsWith("\uFEFF");
            check("S-" + n, n + ": " + b.size() + " lô, không còn GO/BOM/lô rỗng", clean);
            total += b.size();
        }
        check("S4", "Lô đầu của 01_schema.sql là tạo database", DatabaseSetupService.splitBatches(DatabaseSetupService.readScript("01_schema.sql")).get(0).contains("CREATE DATABASE clinic_db"));
        check("S5", "Tách GO không phân biệt hoa thường và có BOM", DatabaseSetupService.splitBatches("\uFEFFSELECT 1\r\nGo\r\nSELECT 2\n  GO  \n\nGO\nSELECT 3").size() == 3);
        System.out.println("  tổng số lô 01+03+04 = " + total);

        // ===== 4. check() với kết nối giả
        DatabaseSetupService.Status st = svc.check(db -> { throw new SQLException("The TCP/IP connection to the host localhost, port 1433 has failed. Error: \"Connection refused: connect\"."); }, s);
        check("C1", "Không kết nối được -> CANNOT_CONNECT + hướng dẫn bật TCP/IP", st.state == DatabaseSetupService.State.CANNOT_CONNECT && st.message.contains("TCP/IP") && st.message.contains("1433"));
        st = svc.check(db -> fakeConnection(db, null, 0, 0), s);
        check("C2", "Chưa có database -> NEEDS_INIT", st.state == DatabaseSetupService.State.NEEDS_INIT && st.message.contains("chưa có database"));
        st = svc.check(db -> fakeConnection(db, 7, 3, 0), s);
        check("C3", "Có database nhưng thiếu bảng -> NEEDS_INIT", st.state == DatabaseSetupService.State.NEEDS_INIT && st.message.contains("3/8"));
        st = svc.check(db -> fakeConnection(db, 7, 8, 0), s);
        check("C4", "Đủ bảng nhưng chưa có dữ liệu -> NEEDS_INIT", st.state == DatabaseSetupService.State.NEEDS_INIT && st.message.contains("chưa có dữ liệu"));
        st = svc.check(db -> fakeConnection(db, 7, 8, 12), s);
        check("C5", "Đủ bảng + dữ liệu -> READY", st.state == DatabaseSetupService.State.READY && st.message.contains("12 tài khoản"));
        st = svc.check(db -> { if (db.equals("master")) return fakeConnection(db, 7, 8, 12); throw new SQLException("Cannot open database \"clinic_db\" requested by the login. The login failed."); }, s);
        check("C6", "Mở được master nhưng không mở được clinic_db -> CANNOT_CONNECT", st.state == DatabaseSetupService.State.CANNOT_CONNECT);

        // ===== 5. initialize() với kết nối giả
        executed.clear(); failAtExecute = -1;
        List<String> prog = new ArrayList<>();
        svc.initialize(db -> fakeConnection(db, null, 0, 0), s, false, prog::add);
        int expect = DatabaseSetupService.splitBatches(DatabaseSetupService.readScript("01_schema.sql")).size()
                + DatabaseSetupService.splitBatches(DatabaseSetupService.readScript("03_seed.sql")).size();
        check("I1", "Không nạp seed lớn: chạy đúng " + expect + " lô (01 + 03), thực tế " + executed.size(), executed.size() == expect);
        check("I2", "Chạy đúng thứ tự: lô đầu tạo database, lô cuối thuộc seed", executed.get(0).contains("CREATE DATABASE") && executed.get(executed.size() - 1).contains("SET NOCOUNT"));
        check("I3", "Có báo tiến độ và dòng hoàn tất", prog.size() == expect + 1 && prog.get(prog.size() - 1).contains("Hoàn tất"));
        executed.clear();
        svc.initialize(db -> fakeConnection(db, null, 0, 0), s, true, null);
        check("I4", "Nạp seed lớn: thêm các lô của 04_seed_mo_rong.sql", executed.size() > expect && executed.get(executed.size() - 1).contains("PRESCRIPTION_DETAIL"));
        executed.clear(); failAtExecute = 5;
        try {
            svc.initialize(db -> fakeConnection(db, null, 0, 0), s, false, null);
            check("I5", "Lỗi ở lô 5 phải ném SetupException", false);
        } catch (DatabaseSetupService.SetupException e) {
            check("I5", "Lỗi ở lô 5: dừng ngay (không chạy tiếp), báo tên file + số lô", executed.size() == 5 && e.getMessage().contains("01_schema.sql") && e.getMessage().contains("lô 5"));
            check("I6", "Thông báo lỗi có đoạn lệnh gây lỗi và chi tiết kỹ thuật", e.getMessage().contains("Đoạn lệnh lỗi") && e.getMessage().contains("Incorrect syntax"));
        }
        failAtExecute = -1;
        try {
            svc.initialize(db -> { throw new SQLException("Login failed for user 'clinic_app'."); }, s, false, null);
            check("I7", "Không kết nối được phải ném SetupException", false);
        } catch (DatabaseSetupService.SetupException e) {
            check("I7", "Không kết nối được -> thông báo tiếng Việt", e.getMessage().contains("Không thể bắt đầu") && e.getMessage().contains("SQL Server and Windows Authentication"));
        }

        // ===== 6. ConnectionDiagnostics với thông báo gốc của driver mssql-jdbc 12.8.1
        DbSettings win = new DbSettings(); DbSettings sql = new DbSettings(); sql.auth = DbSettings.Auth.SQL;
        String[][] cases = {
                {"This driver is not configured for integrated authentication. ClientConnectionId:1", "WIN", "mssql-jdbc_auth"},
                {"Login failed for user 'clinic_app'. ClientConnectionId:2", "SQL", "SQL Server and Windows Authentication"},
                {"Login failed for user 'PC\\ADMIN'. ClientConnectionId:2", "WIN", "Tài khoản Windows"},
                {"Cannot open database \"clinic_db\" requested by the login. The login failed.", "SQL", "Chưa có database"},
                {"The driver could not establish a secure connection to SQL Server by using Secure Sockets Layer (SSL) encryption. Error: \"PKIX path building failed\"", "SQL", "chứng chỉ"},
                {"The server localhost is not configured to listen with TCP/IP.", "SQL", "TCP/IP"},
                {"The TCP/IP connection to the host localhost, port 1433 has failed. Error: \"Connection refused: connect. Verify the connection properties.\"", "SQL", "services.msc"},
                {"No suitable driver found for jdbc:sqlserver://localhost:1433;databaseName=master", "SQL", "chay.bat"},
                {"CREATE DATABASE permission denied in database 'master'.", "WIN", "không đủ quyền"},
        };
        for (String[] c : cases) {
            String msg = ConnectionDiagnostics.explain(new SQLException(c[0]), c[1].equals("WIN") ? win : sql);
            check("D-" + c[2], "'" + c[0].substring(0, Math.min(45, c[0].length())) + "...' -> gợi ý chứa '" + c[2] + "'", msg.contains(c[2]));
        }
        String ul = ConnectionDiagnostics.explain(new SQLException("x", new UnsatisfiedLinkError("no mssql-jdbc_auth-12.8.1.x64 in java.library.path")), win);
        check("D-ULE", "UnsatisfiedLinkError (thiếu DLL) -> hướng dẫn DLL", ul.contains("DLL"));
        String unknown = ConnectionDiagnostics.explain(new SQLException("The TCP/IP connection to the host khong-co.invalid, port 1433 has failed.", new java.net.UnknownHostException("khong-co.invalid")), win);
        check("D-UH", "UnknownHost -> báo không tìm thấy máy chủ (ưu tiên hơn TCP/IP chung)", unknown.contains("Không tìm thấy máy chủ"));

        System.out.println("\n===== SetupTests: " + pass + " PASS / " + fail + " FAIL =====");
        // ===== 7. (Chỉ khi có driver thật trên classpath) thử kết nối tới cổng đóng
        boolean hasDriver = true;
        try { Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver"); } catch (ClassNotFoundException e) { hasDriver = false; }
        DbSettings closed = new DbSettings(); closed.host = "localhost"; closed.port = "1"; closed.auth = DbSettings.Auth.SQL; closed.user = "sa"; closed.password = "x";
        long t0 = System.currentTimeMillis();
        DatabaseSetupService.Status real = svc.check(closed);
        long ms = System.currentTimeMillis() - t0;
        System.out.println("--- Driver thật có trên classpath: " + hasDriver + "; thời gian trả lời: " + ms + " ms");
        System.out.println("--- Trạng thái: " + real.state);
        System.out.println(real.message);
        DbSettings slow = new DbSettings(); slow.host = "10.255.255.1"; slow.port = "1433"; slow.auth = DbSettings.Auth.SQL; slow.user = "sa"; slow.password = "x";
        long t1 = System.currentTimeMillis();
        DatabaseSetupService.Status sl = svc.check(slow);
        System.out.println("--- IP không phản hồi: trả lời sau " + (System.currentTimeMillis() - t1) + " ms (loginTimeout=5 giây) -> " + sl.state);
        // DBConnection báo lỗi bằng DataAccessException
        System.setProperty("clinic.db.config", tmp.resolve("p.properties").toString());
        DbSettings q = new DbSettings(); q.host = "localhost"; q.port = "1"; q.auth = DbSettings.Auth.SQL; q.user = "sa"; q.password = "x"; q.save(); DBConnection.reload();
        try { DBConnection.getConnection(); System.out.println("--- getConnection: KHÔNG lỗi?!"); }
        catch (DataAccessException e) { System.out.println("--- DataAccessException: " + e.getMessage()); }
        System.exit(fail == 0 ? 0 : 1);
    }
}

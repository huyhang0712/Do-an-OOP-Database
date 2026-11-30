import java.lang.reflect.*;
import java.sql.*;
import java.util.*;
import java.util.logging.Logger;
import java.util.regex.*;

/** CHỈ DÙNG KHI TEST: dịch tập câu T-SQL của dự án sang MariaDB để chạy kiểm thử logic. Không phải mã sản phẩm. */
public class TsqlShimDriver implements Driver {
    static { try { DriverManager.registerDriver(new TsqlShimDriver()); } catch (SQLException e) { throw new RuntimeException(e); } }
    static final String PREFIX = "jdbc:tsqlshim:";
    public static final List<String> seen = Collections.synchronizedList(new ArrayList<>());

    static String translate(String sql) {
        String s = sql;
        s = s.replace("[USER]", "`USER`");
        s = s.replaceAll("\\bN'", "'");
        s = s.replace("CAST(GETDATE() AS date)", "CURDATE()");
        boolean forUpdate = false;
        Matcher m = Pattern.compile("\\s*WITH \\(UPDLOCK[^)]*\\)").matcher(s);
        if (m.find()) { forUpdate = true; s = m.replaceAll(""); }
        Integer limit = null;
        Matcher t = Pattern.compile("SELECT TOP \\((\\d+)\\) ").matcher(s);
        if (t.find()) { limit = Integer.parseInt(t.group(1)); s = t.replaceFirst("SELECT "); }
        s = s.replace("SELECT ?, ? WHERE", "SELECT ?, ? FROM DUAL WHERE");
        if (limit != null) s += " LIMIT " + limit;
        if (forUpdate) s += " FOR UPDATE";
        return s;
    }

    @Override public Connection connect(String url, Properties info) throws SQLException {
        if (!acceptsURL(url)) return null;
        String real = "jdbc:" + url.substring(PREFIX.length());
        Connection c = DriverManager.getDriver(real).connect(real, info);
        return (Connection) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{Connection.class}, (p, method, args) -> {
            try {
                if (method.getName().equals("prepareStatement") && args != null && args[0] instanceof String) {
                    String orig = (String) args[0];
                    seen.add(orig);
                    boolean upsert = orig.startsWith("UPDATE SYSTEM_CONFIG SET config_value = ? WHERE config_key = ?; IF @@ROWCOUNT");
                    String tr = upsert ? "INSERT INTO SYSTEM_CONFIG (config_key, config_value) VALUES (?, ?) ON DUPLICATE KEY UPDATE config_value = VALUES(config_value)" : translate(orig);
                    Object[] a2 = args.clone(); a2[0] = tr;
                    PreparedStatement ps = (PreparedStatement) method.invoke(c, a2);
                    if (!upsert) return ps;
                    return Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{PreparedStatement.class}, (pp, mm, aa) -> {
                        if (mm.getName().equals("setString")) { int i = (Integer) aa[0]; if (i == 1) return mm.invoke(ps, 2, aa[1]); if (i == 2) return mm.invoke(ps, 1, aa[1]); return null; }
                        return mm.invoke(ps, aa);
                    });
                }
                return method.invoke(c, args);
            } catch (InvocationTargetException e) { throw e.getCause(); }
        });
    }
    @Override public boolean acceptsURL(String url) { return url != null && url.startsWith(PREFIX); }
    @Override public DriverPropertyInfo[] getPropertyInfo(String u, Properties i) { return new DriverPropertyInfo[0]; }
    @Override public int getMajorVersion() { return 1; }
    @Override public int getMinorVersion() { return 0; }
    @Override public boolean jdbcCompliant() { return false; }
    @Override public Logger getParentLogger() { return null; }
}

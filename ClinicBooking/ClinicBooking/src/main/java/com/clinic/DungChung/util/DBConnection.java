package com.clinic.DungChung.util;

import com.clinic.DungChung.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Tạo kết nối JDBC tới SQL Server theo {@link DbSettings}.
 * Mỗi lần gọi getConnection() trả về một Connection mới; nơi gọi chịu trách nhiệm đóng.
 */
public final class DBConnection {
    private static DbSettings settings;

    private DBConnection() {
    }

    /** Cấu hình đang dùng (nạp lười từ file người dùng hoặc file mặc định). */
    public static synchronized DbSettings currentSettings() {
        if (settings == null) {
            settings = DbSettings.load();
        }
        return settings;
    }

    /** Buộc nạp lại cấu hình (gọi sau khi người dùng lưu cấu hình mới). */
    public static synchronized void reload() {
        settings = null;
    }

    /** Mở kết nối mới tới database {@link DbSettings#DATABASE}. */
    public static Connection getConnection() {
        try {
            return open(currentSettings(), DbSettings.DATABASE);
        } catch (SQLException e) {
            throw new DataAccessException("Không thể kết nối cơ sở dữ liệu: " + ConnectionDiagnostics.firstLine(e), e);
        }
    }

    /** Mở kết nối theo cấu hình chỉ định tới một database cụ thể (ví dụ "master" để tạo database). */
    public static Connection open(DbSettings s, String database) throws SQLException {
        Connection c = DriverManager.getConnection(s.buildUrl(database), s.connectionProperties());
        applySessionOptions(c);
        return c;
    }

    /** Các tùy chọn phiên cần cho index có điều kiện (filtered index) và cột tính toán. Lỗi ở đây được bỏ qua. */
    private static void applySessionOptions(Connection c) {
        try (Statement st = c.createStatement()) {
            st.execute("SET QUOTED_IDENTIFIER ON; SET ANSI_NULLS ON; SET ANSI_PADDING ON; SET ANSI_WARNINGS ON; "
                    + "SET ARITHABORT ON; SET CONCAT_NULL_YIELDS_NULL ON; SET NUMERIC_ROUNDABORT OFF");
        } catch (SQLException ignored) {
            // không ảnh hưởng: mặc định của driver đã đúng
        }
    }

    /** Đóng lần lượt các tài nguyên, bỏ qua lỗi khi đóng. */
    public static void closeQuietly(AutoCloseable... resources) {
        if (resources == null) {
            return;
        }
        for (AutoCloseable resource : resources) {
            if (resource != null) {
                try {
                    resource.close();
                } catch (Exception ignored) {
                    // bỏ qua
                }
            }
        }
    }
}

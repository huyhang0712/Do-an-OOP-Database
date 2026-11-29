package com.clinic.DungChung.util;

import com.clinic.DungChung.exception.DataAccessException;
import com.clinic.DungChung.exception.ServiceException;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Chạy một nhóm thao tác trong cùng một transaction: thành công thì commit, lỗi thì rollback.
 * Các DAO tham gia transaction nhận Connection từ đây.
 */
public final class TransactionManager {

    @FunctionalInterface
    public interface TransactionWork<T> {
        T execute(Connection conn) throws SQLException, ServiceException;
    }

    private TransactionManager() {
    }

    public static <T> T execute(TransactionWork<T> work) throws ServiceException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            T result = work.execute(conn);
            conn.commit();
            return result;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DataAccessException("Lỗi giao dịch cơ sở dữ liệu: " + e.getMessage(), e);
        } catch (ServiceException | RuntimeException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // bỏ qua
                }
                DBConnection.closeQuietly(conn);
            }
        }
    }

    private static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // bỏ qua
            }
        }
    }
}

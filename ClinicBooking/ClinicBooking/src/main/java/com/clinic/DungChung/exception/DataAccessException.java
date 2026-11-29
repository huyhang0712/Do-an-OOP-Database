package com.clinic.DungChung.exception;

/**
 * Lỗi truy cập cơ sở dữ liệu (bọc SQLException). Là unchecked để DAO không phải khai báo throws.
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}

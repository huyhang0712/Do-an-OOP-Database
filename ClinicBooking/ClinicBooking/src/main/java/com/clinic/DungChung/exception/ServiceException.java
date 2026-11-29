package com.clinic.DungChung.exception;

/**
 * Lỗi tầng nghiệp vụ. Thông điệp (getMessage) an toàn để hiển thị trực tiếp cho người dùng.
 */
public class ServiceException extends Exception {

    private static final long serialVersionUID = 1L;

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}

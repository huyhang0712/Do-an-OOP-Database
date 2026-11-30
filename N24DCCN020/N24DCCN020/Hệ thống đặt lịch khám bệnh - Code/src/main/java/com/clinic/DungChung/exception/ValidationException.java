package com.clinic.DungChung.exception;

/**
 * Dữ liệu đầu vào không hợp lệ.
 */
public class ValidationException extends ServiceException {

    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}

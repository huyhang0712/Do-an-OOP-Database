package com.clinic.DungChung.exception;

/**
 * Vi phạm quy tắc nghiệp vụ (sai mật khẩu, tài khoản bị khóa, ca hết chỗ, ...).
 */
public class BusinessException extends ServiceException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }
}

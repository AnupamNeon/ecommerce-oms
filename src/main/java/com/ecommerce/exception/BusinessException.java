package com.ecommerce.exception;

/**
 * General business rule violation (e.g., invalid state transition).
 */
public class BusinessException extends BaseException {

    public BusinessException(String message) {
        super("BIZ_001", message);
    }

    public BusinessException(String errorCode, String message) {
        super(errorCode, message);
    }

    public BusinessException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
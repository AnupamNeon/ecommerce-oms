package com.ecommerce.exception;

/**
 * Thrown when input validation fails (format, range, null checks).
 */
public class ValidationException extends BusinessException {

    public ValidationException(String message) {
        super("BIZ_004", message);
    }
}
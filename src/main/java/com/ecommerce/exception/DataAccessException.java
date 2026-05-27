package com.ecommerce.exception;

/**
 * Wraps SQLException / JDBC-level failures.
 */
public class DataAccessException extends BaseException {

    public DataAccessException(String message, Throwable cause) {
        super("DAO_001", message, cause);
    }

    public DataAccessException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
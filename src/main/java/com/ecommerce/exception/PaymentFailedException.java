package com.ecommerce.exception;

/**
 * Thrown when payment processing fails.
 */
public class PaymentFailedException extends BusinessException {

    public PaymentFailedException(String message) {
        super("BIZ_003", message);
    }

    public PaymentFailedException(String message, Throwable cause) {
        super("BIZ_003", message, cause);
    }
}
package com.ecommerce.exception;

/**
 * Thrown when order quantity exceeds available inventory.
 */
public class InsufficientStockException extends BusinessException {

    private final int productId;
    private final int requested;
    private final int available;

    public InsufficientStockException(int productId, int requested, int available) {
        super("BIZ_002",
                String.format("Insufficient stock for product ID %d: requested=%d, available=%d",
                        productId, requested, available));
        this.productId = productId;
        this.requested = requested;
        this.available = available;
    }

    public int getProductId()  { return productId; }
    public int getRequested()  { return requested; }
    public int getAvailable()  { return available; }
}
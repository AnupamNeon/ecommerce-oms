package com.ecommerce.model;

import java.math.BigDecimal;

/**
 * Transient DTO representing a shopping cart entry.
 * Not persisted — used to collect order line items before checkout.
 */
public class CartItem {

    private final int productId;
    private final String productName;
    private final BigDecimal unitPrice;
    private int quantity;

    public CartItem(int productId, String productName, BigDecimal unitPrice, int quantity) {
        this.productId  = productId;
        this.productName = productName;
        this.unitPrice  = unitPrice;
        this.quantity   = quantity;
    }

    public int getProductId()                  { return productId; }
    public String getProductName()             { return productName; }
    public BigDecimal getUnitPrice()           { return unitPrice; }
    public int getQuantity()                   { return quantity; }

    public void setQuantity(int quantity)      { this.quantity = quantity; }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return String.format("CartItem{productId=%d, name='%s', qty=%d, unitPrice=%.2f, lineTotal=%.2f}",
                productId, productName, quantity, unitPrice, getLineTotal());
    }
}
package com.ecommerce.model;

import java.math.BigDecimal;

public class OrderItem {

    private int id;
    private int orderId;
    private int productId;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal lineTotal;

    // Transient — populated via JOINs for display
    private String productName;

    public OrderItem() {}

    public OrderItem(int productId, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.quantity  = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    // ---------- Getters & Setters ----------
    public int getId()                              { return id; }
    public void setId(int id)                       { this.id = id; }

    public int getOrderId()                         { return orderId; }
    public void setOrderId(int orderId)             { this.orderId = orderId; }

    public int getProductId()                       { return productId; }
    public void setProductId(int productId)         { this.productId = productId; }

    public int getQuantity()                        { return quantity; }
    public void setQuantity(int quantity)           { this.quantity = quantity; }

    public BigDecimal getUnitPrice()                { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice)  { this.unitPrice = unitPrice; }

    public BigDecimal getLineTotal()                { return lineTotal; }
    public void setLineTotal(BigDecimal lineTotal)  { this.lineTotal = lineTotal; }

    public String getProductName()                  { return productName; }
    public void setProductName(String name)         { this.productName = name; }

    @Override
    public String toString() {
        return String.format("OrderItem{id=%d, productId=%d, qty=%d, unitPrice=%.2f, lineTotal=%.2f, product='%s'}",
                id, productId, quantity, unitPrice, lineTotal,
                productName != null ? productName : "");
    }
}
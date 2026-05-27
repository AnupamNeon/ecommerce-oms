package com.ecommerce.model;

import java.time.LocalDateTime;

public class Inventory {

    private int id;
    private int productId;
    private int quantity;
    private int lowStockThreshold;
    private LocalDateTime lastRestocked;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Transient — populated via JOIN
    private String productName;

    public Inventory() {}

    // ---------- Getters & Setters ----------
    public int getId()                                  { return id; }
    public void setId(int id)                           { this.id = id; }

    public int getProductId()                           { return productId; }
    public void setProductId(int productId)             { this.productId = productId; }

    public int getQuantity()                            { return quantity; }
    public void setQuantity(int quantity)               { this.quantity = quantity; }

    public int getLowStockThreshold()                   { return lowStockThreshold; }
    public void setLowStockThreshold(int threshold)     { this.lowStockThreshold = threshold; }

    public LocalDateTime getLastRestocked()             { return lastRestocked; }
    public void setLastRestocked(LocalDateTime lr)      { this.lastRestocked = lr; }

    public LocalDateTime getCreatedAt()                 { return createdAt; }
    public void setCreatedAt(LocalDateTime cat)         { this.createdAt = cat; }

    public LocalDateTime getUpdatedAt()                 { return updatedAt; }
    public void setUpdatedAt(LocalDateTime uat)         { this.updatedAt = uat; }

    public String getProductName()                      { return productName; }
    public void setProductName(String name)             { this.productName = name; }

    public boolean isLowStock() {
        return quantity <= lowStockThreshold;
    }

    @Override
    public String toString() {
        return String.format("Inventory{productId=%d, qty=%d, threshold=%d, lowStock=%s, product='%s'}",
                productId, quantity, lowStockThreshold, isLowStock(),
                productName != null ? productName : "");
    }
}
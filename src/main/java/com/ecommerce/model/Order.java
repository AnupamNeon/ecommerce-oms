package com.ecommerce.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {

    private int id;
    private int customerId;
    private BigDecimal totalAmount;
    private String status;   // PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Transient — not persisted directly; populated via JOIN
    private String customerName;
    private List<OrderItem> items = new ArrayList<>();

    public Order() {}

    public Order(int customerId, BigDecimal totalAmount, String status) {
        this.customerId  = customerId;
        this.totalAmount = totalAmount;
        this.status      = status;
    }

    // ---------- Getters & Setters ----------
    public int getId()                              { return id; }
    public void setId(int id)                       { this.id = id; }

    public int getCustomerId()                      { return customerId; }
    public void setCustomerId(int customerId)       { this.customerId = customerId; }

    public BigDecimal getTotalAmount()              { return totalAmount; }
    public void setTotalAmount(BigDecimal total)    { this.totalAmount = total; }

    public String getStatus()                       { return status; }
    public void setStatus(String status)            { this.status = status; }

    public LocalDateTime getCreatedAt()             { return createdAt; }
    public void setCreatedAt(LocalDateTime cat)     { this.createdAt = cat; }

    public LocalDateTime getUpdatedAt()             { return updatedAt; }
    public void setUpdatedAt(LocalDateTime uat)     { this.updatedAt = uat; }

    public String getCustomerName()                 { return customerName; }
    public void setCustomerName(String name)        { this.customerName = name; }

    public List<OrderItem> getItems()               { return items; }
    public void setItems(List<OrderItem> items)     { this.items = items; }
    public void addItem(OrderItem item)             { this.items.add(item); }

    @Override
    public String toString() {
        return String.format("Order{id=%d, customerId=%d, total=%.2f, status='%s', items=%d}",
                id, customerId, totalAmount, status, items.size());
    }
}
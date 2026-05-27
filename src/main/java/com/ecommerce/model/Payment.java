package com.ecommerce.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {

    private int id;
    private int orderId;
    private BigDecimal amount;
    private String paymentMethod;  // CREDIT_CARD, DEBIT_CARD, UPI, NET_BANKING, CASH
    private String status;         // PENDING, SUCCESS, FAILED, REFUNDED
    private LocalDateTime paymentDate;

    public Payment() {}

    public Payment(int orderId, BigDecimal amount, String paymentMethod, String status) {
        this.orderId       = orderId;
        this.amount        = amount;
        this.paymentMethod = paymentMethod;
        this.status        = status;
    }

    // ---------- Getters & Setters ----------
    public int getId()                                  { return id; }
    public void setId(int id)                           { this.id = id; }

    public int getOrderId()                             { return orderId; }
    public void setOrderId(int orderId)                 { this.orderId = orderId; }

    public BigDecimal getAmount()                       { return amount; }
    public void setAmount(BigDecimal amount)            { this.amount = amount; }

    public String getPaymentMethod()                    { return paymentMethod; }
    public void setPaymentMethod(String method)         { this.paymentMethod = method; }

    public String getStatus()                           { return status; }
    public void setStatus(String status)                { this.status = status; }

    public LocalDateTime getPaymentDate()               { return paymentDate; }
    public void setPaymentDate(LocalDateTime pd)        { this.paymentDate = pd; }

    @Override
    public String toString() {
        return String.format("Payment{id=%d, orderId=%d, amount=%.2f, method='%s', status='%s'}",
                id, orderId, amount, paymentMethod, status);
    }
}
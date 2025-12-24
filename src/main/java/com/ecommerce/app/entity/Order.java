package com.ecommerce.app.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private LocalDateTime orderDate;

    private double totalAmount;
    @Column(name = "razorpay_payment_id")
    private String razorpayPaymentId;


    @Column(nullable = false)
    private String status;   // PLACED, CANCELLED, DELIVERED

    // ✅ PAYMENT FIELDS (REQUIRED)
    @Column(nullable = false)
    private String paymentMode;     // ONLINE / COD

    @Column(nullable = false)
    private String paymentStatus;   // PAID / PENDING / FAILED

    @OneToMany(
        mappedBy = "order",
        cascade = CascadeType.ALL,
        fetch = FetchType.EAGER
    )
    private List<OrderItem> items;

    // ================= GETTERS =================

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }
    public String getRazorpayPaymentId() {
        return razorpayPaymentId;
    }

    public void setRazorpayPaymentId(String razorpayPaymentId) {
        this.razorpayPaymentId = razorpayPaymentId;
    }


    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    // ================= SETTERS =================

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
}

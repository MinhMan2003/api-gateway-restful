package com.apigateway.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_code", nullable = false, unique = true, length = 50)
    private String orderCode; // Mã đơn hàng

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "machine_id", nullable = false)
    private Machine machine;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false)
    private OrderStatus orderStatus = OrderStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "total_amount", nullable = false)
    private Double totalAmount; // Tổng tiền

    @Column(name = "payment_method", length = 50)
    private String paymentMethod; // Phương thức thanh toán

    @Column(name = "customer_name", length = 255)
    private String customerName; // Tên khách hàng (nếu có)

    @Column(name = "customer_phone", length = 20)
    private String customerPhone; // Số điện thoại khách hàng

    @Column(name = "note", length = 500)
    private String note; // Ghi chú

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt; // Thời gian hoàn thành

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt; // Thời gian hủy

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (orderCode == null || orderCode.isEmpty()) {
            orderCode = generateOrderCode();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (orderStatus == OrderStatus.COMPLETED && completedAt == null) {
            completedAt = LocalDateTime.now();
        }
        if (orderStatus == OrderStatus.CANCELLED && cancelledAt == null) {
            cancelledAt = LocalDateTime.now();
        }
    }

    public void addOrderItem(OrderItem item) {
        orderItems.add(item);
        item.setOrder(this);
    }

    public void removeOrderItem(OrderItem item) {
        orderItems.remove(item);
        item.setOrder(null);
    }

    private String generateOrderCode() {
        return "ORD" + System.currentTimeMillis();
    }

    public boolean canBeCancelled() {
        return paymentStatus == PaymentStatus.PENDING && 
               (orderStatus == OrderStatus.PENDING || orderStatus == OrderStatus.PROCESSING);
    }
}

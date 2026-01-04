package com.apigateway.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "payment_transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "payos_code", unique = true, length = 50)
    private String payosCode; // Mã giao dịch từ PayOS

    @Column(name = "qr_code", length = 1000)
    private String qrCode; // Mã QR thanh toán

    @Column(name = "checkout_url", length = 500)
    private String checkoutUrl; // URL thanh toán

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentTransactionStatus status = PaymentTransactionStatus.PENDING;

    @Column(name = "amount", nullable = false)
    private Double amount; // Số tiền thanh toán

    @Column(name = "description", length = 500)
    private String description; // Mô tả giao dịch

    @Column(name = "payos_response", columnDefinition = "TEXT")
    private String payosResponse; // Response từ PayOS (JSON)

    @Column(name = "webhook_data", columnDefinition = "TEXT")
    private String webhookData; // Dữ liệu webhook từ PayOS (JSON)

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "expired_at")
    private LocalDateTime expiredAt; // Thời gian hết hạn (5 phút)

    @Column(name = "paid_at")
    private LocalDateTime paidAt; // Thời gian thanh toán thành công

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        // Mặc định hết hạn sau 5 phút
        expiredAt = LocalDateTime.now().plusMinutes(5);
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public boolean isExpired() {
        return expiredAt != null && LocalDateTime.now().isAfter(expiredAt);
    }
}



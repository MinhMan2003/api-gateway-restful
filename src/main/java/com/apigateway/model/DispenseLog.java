package com.apigateway.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "dispense_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DispenseLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "machine_id", nullable = false)
    private Machine machine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "slot_code", length = 10)
    private String slotCode; // Vị trí xả hàng (A1, A2...)

    @Column(name = "quantity", nullable = false)
    private Integer quantity; // Số lượng xả

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DispenseStatus status = DispenseStatus.PENDING;

    @Column(name = "message", length = 500)
    private String message; // Thông báo kết quả

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}



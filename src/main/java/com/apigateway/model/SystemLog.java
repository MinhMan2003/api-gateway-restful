package com.apigateway.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "system_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "log_level", nullable = false)
    private LogLevel logLevel;

    @Column(name = "category", length = 100)
    private String category; // "PAYMENT", "DISPENSE", "INVENTORY", "MACHINE", "SYSTEM"

    @Column(name = "message", nullable = false, length = 2000)
    private String message;

    @Column(name = "details", columnDefinition = "TEXT")
    private String details; // JSON hoặc text chi tiết

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "machine_id")
    private Machine machine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @Column(name = "error_stack", columnDefinition = "TEXT")
    private String errorStack; // Stack trace nếu có lỗi

    @Column(name = "user_id", length = 100)
    private String userId; // User gây ra lỗi (nếu có)

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}



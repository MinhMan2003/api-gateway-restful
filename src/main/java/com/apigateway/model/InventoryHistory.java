package com.apigateway.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "machine_id", nullable = false)
    private Machine machine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private InventoryHistoryType type; // IN (Nhập) hoặc OUT (Xuất)

    @Column(name = "quantity", nullable = false)
    private Integer quantity; // Số lượng nhập/xuất

    @Column(name = "quantity_before", nullable = false)
    private Integer quantityBefore; // Số lượng trước khi thay đổi

    @Column(name = "quantity_after", nullable = false)
    private Integer quantityAfter; // Số lượng sau khi thay đổi

    @Column(name = "note", length = 500)
    private String note; // Ghi chú

    @Column(name = "created_by", length = 100)
    private String createdBy; // Người thực hiện

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}



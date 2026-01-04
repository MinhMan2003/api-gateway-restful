package com.apigateway.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "machine_slots", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"machine_id", "slot_code"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MachineSlot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "machine_id", nullable = false)
    private Machine machine;

    @Column(name = "slot_code", nullable = false, length = 10)
    private String slotCode; // Mã vị trí: A1, A2, B1, B2, C1, C2...

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product; // Sản phẩm được đặt ở vị trí này

    @Column(name = "row_position")
    private Integer rowPosition; // Vị trí hàng (A=1, B=2, C=3...)

    @Column(name = "column_position")
    private Integer columnPosition; // Vị trí cột (1, 2, 3...)

    @Column(name = "capacity")
    private Integer capacity; // Sức chứa tối đa của slot

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true; // Slot có hoạt động không

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}



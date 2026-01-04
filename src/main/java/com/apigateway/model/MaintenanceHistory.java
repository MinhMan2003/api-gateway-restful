package com.apigateway.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "maintenance_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "machine_id", nullable = false)
    private Machine machine;

    @Enumerated(EnumType.STRING)
    @Column(name = "maintenance_type", nullable = false)
    private MaintenanceType maintenanceType;

    @Column(name = "description", length = 1000)
    private String description; // Mô tả công việc bảo trì

    @Column(name = "cost")
    private Double cost; // Chi phí bảo trì

    @Column(name = "performed_by", length = 100)
    private String performedBy; // Người thực hiện

    @Column(name = "maintenance_date", nullable = false)
    private LocalDateTime maintenanceDate; // Ngày bảo trì

    @Column(name = "next_maintenance_date")
    private LocalDateTime nextMaintenanceDate; // Ngày bảo trì tiếp theo dự kiến

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}



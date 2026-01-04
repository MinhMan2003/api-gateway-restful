package com.apigateway.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "machines")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Machine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code; // Mã máy

    @Column(name = "name", nullable = false, length = 255)
    private String name; // Tên máy

    @Column(name = "location", length = 255)
    private String location; // Vị trí đặt máy

    @Column(name = "status", nullable = false)
    private Boolean status = true; // Trạng thái hoạt động

    @Column(name = "is_online", nullable = false)
    private Boolean isOnline = false; // Trạng thái online/offline

    @Column(name = "last_online_at")
    private LocalDateTime lastOnlineAt; // Thời gian online cuối cùng

    @Column(name = "temperature")
    private Double temperature; // Nhiệt độ máy lạnh (°C)

    @Column(name = "last_temperature_update")
    private LocalDateTime lastTemperatureUpdate; // Thời gian cập nhật nhiệt độ cuối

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


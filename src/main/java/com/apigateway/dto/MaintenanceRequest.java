package com.apigateway.dto;

import com.apigateway.model.MaintenanceType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceRequest {
    @NotNull(message = "Loại bảo trì không được để trống")
    private MaintenanceType maintenanceType;

    private String description;

    private Double cost;

    private String performedBy;

    @NotNull(message = "Ngày bảo trì không được để trống")
    private LocalDateTime maintenanceDate;

    private LocalDateTime nextMaintenanceDate;
}



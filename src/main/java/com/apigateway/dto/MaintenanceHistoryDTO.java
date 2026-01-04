package com.apigateway.dto;

import com.apigateway.model.MaintenanceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceHistoryDTO {
    private Long id;
    private MachineDTO machine;
    private MaintenanceType maintenanceType;
    private String description;
    private Double cost;
    private String performedBy;
    private LocalDateTime maintenanceDate;
    private LocalDateTime nextMaintenanceDate;
    private LocalDateTime createdAt;
}



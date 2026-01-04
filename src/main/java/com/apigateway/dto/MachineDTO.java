package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MachineDTO {
    private Long id;
    private String code;
    private String name;
    private String location;
    private Boolean status;
    private Boolean isOnline;
    private LocalDateTime lastOnlineAt;
    private Double temperature;
    private LocalDateTime lastTemperatureUpdate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


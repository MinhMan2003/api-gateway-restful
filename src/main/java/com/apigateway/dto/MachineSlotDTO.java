package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MachineSlotDTO {
    private Long id;
    private MachineDTO machine;
    private String slotCode;
    private ProductDTO product;
    private Integer rowPosition;
    private Integer columnPosition;
    private Integer capacity;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}



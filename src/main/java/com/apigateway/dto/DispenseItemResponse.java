package com.apigateway.dto;

import com.apigateway.model.DispenseStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DispenseItemResponse {
    private Long id;
    private ProductDTO product;
    private String slotCode;
    private Integer quantity;
    private DispenseStatus status;
    private String message;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Integer animationDuration; // Thời gian animation (giây)
}



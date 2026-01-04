package com.apigateway.dto;

import com.apigateway.model.DispenseStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DispenseResponse {
    private Long orderId;
    private String orderCode;
    private DispenseStatus overallStatus;
    private String message;
    private List<DispenseItemResponse> items = new ArrayList<>();
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Integer totalItems;
    private Integer successItems;
    private Integer failedItems;
}



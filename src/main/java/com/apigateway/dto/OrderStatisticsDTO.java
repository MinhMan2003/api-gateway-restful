package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatisticsDTO {
    private Integer totalOrders;
    private Integer successfulOrders; // COMPLETED hoặc DISPENSED
    private Integer failedOrders; // CANCELLED hoặc FAILED
    private Integer pendingOrders; // PENDING hoặc PROCESSING
    private Double successRate; // Tỉ lệ thành công (%)
    private Double failureRate; // Tỉ lệ thất bại (%)
    private Map<String, Integer> ordersByStatus = new HashMap<>();
}



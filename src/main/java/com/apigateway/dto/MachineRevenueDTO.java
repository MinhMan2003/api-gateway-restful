package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MachineRevenueDTO {
    private MachineDTO machine;
    private Double totalRevenue;
    private Integer totalOrders;
    private Integer successfulOrders;
    private Integer failedOrders;
    private Double averageOrderValue;
}



package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DispenseRequest {
    private Long orderId;
    private Boolean simulate = false; // Mô phỏng xả hàng (không thực sự xả)
}



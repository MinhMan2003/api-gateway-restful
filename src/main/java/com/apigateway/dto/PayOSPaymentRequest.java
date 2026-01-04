package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayOSPaymentRequest {
    private Long orderId;
    private String description;
    private Integer expiredAt; // Thời gian hết hạn (giây), mặc định 300 (5 phút)
}



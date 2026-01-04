package com.apigateway.dto;

import com.apigateway.model.PaymentTransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentTransactionDTO {
    private Long id;
    private OrderDTO order;
    private String payosCode;
    private String qrCode;
    private String checkoutUrl;
    private PaymentTransactionStatus status;
    private Double amount;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime expiredAt;
    private LocalDateTime paidAt;
    private Boolean isExpired;
}



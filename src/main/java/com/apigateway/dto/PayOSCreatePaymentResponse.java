package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayOSCreatePaymentResponse {
    private Integer code;
    private String desc;
    private PayOSData data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PayOSData {
        private String bin;
        private String checkoutUrl;
        private String accountNumber;
        private String accountName;
        private Long amount;
        private String description;
        private String orderCode;
        private String currency;
        private String paymentLinkId;
        private String qrCode;
    }
}



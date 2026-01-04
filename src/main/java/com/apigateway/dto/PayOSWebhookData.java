package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayOSWebhookData {
    private String code;
    private String desc;
    private PayOSWebhookDataItem data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PayOSWebhookDataItem {
        private String orderCode;
        private Long amount;
        private String description;
        private String accountNumber;
        private String accountName;
        private String counterAccountBankId;
        private String counterAccountBankName;
        private String counterAccountName;
        private String counterAccountNumber;
        private String reference;
        private String transactionDateTime;
        private String virtualAccountName;
        private String virtualAccountNumber;
    }
}



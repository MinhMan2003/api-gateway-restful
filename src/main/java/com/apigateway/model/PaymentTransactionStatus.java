package com.apigateway.model;

public enum PaymentTransactionStatus {
    PENDING("Chờ thanh toán"),
    PROCESSING("Đang xử lý"),
    PAID("Đã thanh toán"),
    EXPIRED("Hết hạn"),
    CANCELLED("Đã hủy"),
    FAILED("Thất bại");

    private final String displayName;

    PaymentTransactionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}



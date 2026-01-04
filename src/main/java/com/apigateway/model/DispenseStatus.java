package com.apigateway.model;

public enum DispenseStatus {
    PENDING("Chờ xả hàng"),
    DISPENSING("Đang xả hàng"),
    SUCCESS("Xả hàng thành công"),
    FAILED("Xả hàng thất bại"),
    CANCELLED("Đã hủy");

    private final String displayName;

    DispenseStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}



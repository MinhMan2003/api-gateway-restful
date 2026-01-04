package com.apigateway.model;

public enum AlertSeverity {
    INFO("Thông tin"),
    WARNING("Cảnh báo"),
    ERROR("Lỗi"),
    CRITICAL("Nghiêm trọng");

    private final String displayName;

    AlertSeverity(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}



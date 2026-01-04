package com.apigateway.model;

public enum LogLevel {
    DEBUG("Debug"),
    INFO("Thông tin"),
    WARN("Cảnh báo"),
    ERROR("Lỗi"),
    FATAL("Nghiêm trọng");

    private final String displayName;

    LogLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}



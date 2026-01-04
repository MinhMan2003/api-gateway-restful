package com.apigateway.model;

public enum MaintenanceType {
    ROUTINE("Bảo trì định kỳ"),
    REPAIR("Sửa chữa"),
    CLEANING("Vệ sinh"),
    INSPECTION("Kiểm tra"),
    UPGRADE("Nâng cấp"),
    OTHER("Khác");

    private final String displayName;

    MaintenanceType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}



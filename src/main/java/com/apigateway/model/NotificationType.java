package com.apigateway.model;

public enum NotificationType {
    LOW_STOCK("Cảnh báo tồn kho thấp"),
    MACHINE_OFFLINE("Máy offline"),
    HIGH_TEMPERATURE("Nhiệt độ cao"),
    STUCK_PRODUCT("Kẹt hàng"),
    SYSTEM_ERROR("Lỗi hệ thống"),
    PAYMENT_FAILED("Thanh toán thất bại"),
    DISPENSE_FAILED("Xả hàng thất bại"),
    MAINTENANCE_DUE("Đến hạn bảo trì");

    private final String displayName;

    NotificationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}



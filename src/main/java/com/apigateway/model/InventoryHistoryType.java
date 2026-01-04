package com.apigateway.model;

public enum InventoryHistoryType {
    IN("Nhập hàng"),
    OUT("Xuất hàng"),
    ADJUSTMENT("Điều chỉnh");

    private final String displayName;

    InventoryHistoryType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}



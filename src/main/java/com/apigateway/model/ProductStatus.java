package com.apigateway.model;

public enum ProductStatus {
    CON_HANG("Còn hàng"),
    HET_HANG("Hết hàng"),
    TAM_NGUNG_BAN("Tạm ngưng bán");

    private final String displayName;

    ProductStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}



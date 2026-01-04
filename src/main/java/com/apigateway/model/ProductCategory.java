package com.apigateway.model;

public enum ProductCategory {
    NUOC_NGOT("Nước ngọt"),
    NUOC_SUOI("Nước suối"),
    CA_PHE("Cà phê"),
    TRA("Trà"),
    NUOC_TANG_LUC("Nước tăng lực");

    private final String displayName;

    ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}



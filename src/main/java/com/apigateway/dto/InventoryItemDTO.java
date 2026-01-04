package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItemDTO {
    private ProductDTO product;
    private Integer quantity;
    private Integer threshold;
    private Boolean lowStock;
}



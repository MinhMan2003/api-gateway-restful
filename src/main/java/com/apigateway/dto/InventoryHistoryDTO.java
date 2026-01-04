package com.apigateway.dto;

import com.apigateway.model.InventoryHistoryType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryHistoryDTO {
    private Long id;
    private MachineDTO machine;
    private ProductDTO product;
    private InventoryHistoryType type;
    private Integer quantity;
    private Integer quantityBefore;
    private Integer quantityAfter;
    private String note;
    private String createdBy;
    private LocalDateTime createdAt;
}



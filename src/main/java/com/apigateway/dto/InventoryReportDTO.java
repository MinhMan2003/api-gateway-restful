package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReportDTO {
    private MachineDTO machine;
    private List<InventoryItemDTO> items;
    private Integer totalItems;
    private Integer lowStockCount;
}



package com.apigateway.dto;

import com.apigateway.model.ProductCategory;
import com.apigateway.model.ProductStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long id;
    private String name;
    private ProductCategory category;
    private String imageUrl;
    private Double basePrice;
    private ProductStatus status;
    private List<PriceScheduleDTO> priceSchedules = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}



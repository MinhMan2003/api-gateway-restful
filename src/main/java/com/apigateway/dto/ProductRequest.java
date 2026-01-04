package com.apigateway.dto;

import com.apigateway.model.ProductCategory;
import com.apigateway.model.ProductStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {
    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Size(max = 255, message = "Tên sản phẩm không được vượt quá 255 ký tự")
    private String name;

    @NotNull(message = "Danh mục sản phẩm không được để trống")
    private ProductCategory category;

    @NotNull(message = "Giá cơ bản không được để trống")
    @DecimalMin(value = "0.0", message = "Giá cơ bản phải lớn hơn hoặc bằng 0")
    private Double basePrice;

    private ProductStatus status = ProductStatus.CON_HANG;

    private List<PriceScheduleDTO> priceSchedules = new ArrayList<>();
}



package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TopProductDTO {
    private ProductDTO product;
    private Long totalQuantity; // Tổng số lượng bán
    private Double totalRevenue; // Tổng doanh thu
    private Integer orderCount; // Số đơn hàng
    private Double averagePrice; // Giá trung bình
}



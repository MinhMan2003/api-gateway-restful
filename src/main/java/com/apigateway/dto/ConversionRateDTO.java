package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversionRateDTO {
    private Integer totalOrdersCreated; // Tổng số đơn hàng được tạo
    private Integer ordersPaid; // Số đơn hàng đã thanh toán
    private Integer ordersDispensed; // Số đơn hàng đã xả hàng
    private Integer ordersCompleted; // Số đơn hàng hoàn thành
    private Double paymentConversionRate; // Tỉ lệ thanh toán (%)
    private Double dispenseConversionRate; // Tỉ lệ xả hàng (%)
    private Double completionConversionRate; // Tỉ lệ hoàn thành (%)
    private Double overallConversionRate; // Tỉ lệ chuyển đổi tổng thể (từ tạo đơn đến hoàn thành)
}



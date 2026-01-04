package com.apigateway.dto;

import com.apigateway.model.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {
    @NotNull(message = "ID máy không được để trống")
    private Long machineId;

    @NotEmpty(message = "Danh sách sản phẩm không được để trống")
    private List<OrderItemRequest> orderItems;

    private String paymentMethod;

    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    private String customerName;

    private String customerPhone;

    private String note;
}



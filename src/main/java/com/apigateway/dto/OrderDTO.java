package com.apigateway.dto;

import com.apigateway.model.OrderStatus;
import com.apigateway.model.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private String orderCode;
    private MachineDTO machine;
    private OrderStatus orderStatus;
    private PaymentStatus paymentStatus;
    private Double totalAmount;
    private String paymentMethod;
    private String customerName;
    private String customerPhone;
    private String note;
    private List<OrderItemDTO> orderItems = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
}



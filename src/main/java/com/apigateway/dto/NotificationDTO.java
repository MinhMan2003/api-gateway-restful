package com.apigateway.dto;

import com.apigateway.model.AlertSeverity;
import com.apigateway.model.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {
    private Long id;
    private NotificationType type;
    private AlertSeverity severity;
    private String title;
    private String message;
    private MachineDTO machine;
    private ProductDTO product;
    private OrderDTO order;
    private Boolean isRead;
    private Boolean isResolved;
    private LocalDateTime resolvedAt;
    private String resolvedBy;
    private LocalDateTime createdAt;
}



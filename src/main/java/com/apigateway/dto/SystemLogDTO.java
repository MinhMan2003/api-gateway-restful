package com.apigateway.dto;

import com.apigateway.model.LogLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemLogDTO {
    private Long id;
    private LogLevel logLevel;
    private String category;
    private String message;
    private String details;
    private MachineDTO machine;
    private OrderDTO order;
    private String errorStack;
    private String userId;
    private String ipAddress;
    private LocalDateTime createdAt;
}



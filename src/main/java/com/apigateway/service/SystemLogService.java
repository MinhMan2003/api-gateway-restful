package com.apigateway.service;

import com.apigateway.dto.SystemLogDTO;
import com.apigateway.model.*;
import com.apigateway.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SystemLogService {

    private final SystemLogRepository systemLogRepository;
    private final MachineRepository machineRepository;
    private final OrderRepository orderRepository;
    private final MachineService machineService;
    private final OrderService orderService;

    @Transactional
    public SystemLog createLog(LogLevel logLevel, String category, String message,
                              String details, Machine machine, Order order,
                              String errorStack, String userId, String ipAddress) {
        SystemLog log = new SystemLog();
        log.setLogLevel(logLevel);
        log.setCategory(category);
        log.setMessage(message);
        log.setDetails(details);
        log.setMachine(machine);
        log.setOrder(order);
        log.setErrorStack(errorStack);
        log.setUserId(userId);
        log.setIpAddress(ipAddress);

        return systemLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public List<SystemLogDTO> getAllLogs() {
        return systemLogRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SystemLogDTO> getErrorLogs() {
        return systemLogRepository.findErrorLogs().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SystemLogDTO> getLogsByCategory(String category) {
        return systemLogRepository.findByCategory(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SystemLogDTO> getLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return systemLogRepository.findByDateRange(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SystemLogDTO> getErrorLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return systemLogRepository.findErrorLogsByDateRange(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private SystemLogDTO convertToDTO(SystemLog log) {
        SystemLogDTO dto = new SystemLogDTO();
        dto.setId(log.getId());
        dto.setLogLevel(log.getLogLevel());
        dto.setCategory(log.getCategory());
        dto.setMessage(log.getMessage());
        dto.setDetails(log.getDetails());
        dto.setErrorStack(log.getErrorStack());
        dto.setUserId(log.getUserId());
        dto.setIpAddress(log.getIpAddress());
        dto.setCreatedAt(log.getCreatedAt());

        if (log.getMachine() != null) {
            dto.setMachine(machineService.getMachineById(log.getMachine().getId()));
        }
        if (log.getOrder() != null) {
            dto.setOrder(orderService.getOrderById(log.getOrder().getId()));
        }

        return dto;
    }
}



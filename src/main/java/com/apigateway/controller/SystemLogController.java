package com.apigateway.controller;

import com.apigateway.dto.SystemLogDTO;
import com.apigateway.service.SystemLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SystemLogController {

    private final SystemLogService systemLogService;

    @GetMapping
    public ResponseEntity<List<SystemLogDTO>> getAllLogs() {
        List<SystemLogDTO> logs = systemLogService.getAllLogs();
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/errors")
    public ResponseEntity<List<SystemLogDTO>> getErrorLogs() {
        List<SystemLogDTO> logs = systemLogService.getErrorLogs();
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<SystemLogDTO>> getLogsByCategory(@PathVariable String category) {
        List<SystemLogDTO> logs = systemLogService.getLogsByCategory(category);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/range")
    public ResponseEntity<List<SystemLogDTO>> getLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<SystemLogDTO> logs = systemLogService.getLogsByDateRange(startDate, endDate);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/errors/range")
    public ResponseEntity<List<SystemLogDTO>> getErrorLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<SystemLogDTO> logs = systemLogService.getErrorLogsByDateRange(startDate, endDate);
        return ResponseEntity.ok(logs);
    }
}



package com.apigateway.controller;

import com.apigateway.dto.MaintenanceHistoryDTO;
import com.apigateway.dto.MaintenanceRequest;
import com.apigateway.service.MaintenanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/maintenance")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    @GetMapping
    public ResponseEntity<List<MaintenanceHistoryDTO>> getAllMaintenanceHistory() {
        List<MaintenanceHistoryDTO> history = maintenanceService.getAllMaintenanceHistory();
        return ResponseEntity.ok(history);
    }

    @GetMapping("/machine/{machineId}")
    public ResponseEntity<List<MaintenanceHistoryDTO>> getMaintenanceHistoryByMachine(@PathVariable Long machineId) {
        List<MaintenanceHistoryDTO> history = maintenanceService.getMaintenanceHistoryByMachine(machineId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/machine/{machineId}/range")
    public ResponseEntity<List<MaintenanceHistoryDTO>> getMaintenanceHistoryByDateRange(
            @PathVariable Long machineId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<MaintenanceHistoryDTO> history = maintenanceService.getMaintenanceHistoryByDateRange(
                machineId, startDate, endDate);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<MaintenanceHistoryDTO>> getUpcomingMaintenances() {
        List<MaintenanceHistoryDTO> history = maintenanceService.getUpcomingMaintenances();
        return ResponseEntity.ok(history);
    }

    @PostMapping("/machine/{machineId}")
    public ResponseEntity<MaintenanceHistoryDTO> createMaintenanceHistory(
            @PathVariable Long machineId,
            @Valid @RequestBody MaintenanceRequest request) {
        MaintenanceHistoryDTO history = maintenanceService.createMaintenanceHistory(machineId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(history);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaintenanceHistoryDTO> updateMaintenanceHistory(
            @PathVariable Long id,
            @Valid @RequestBody MaintenanceRequest request) {
        MaintenanceHistoryDTO history = maintenanceService.updateMaintenanceHistory(id, request);
        return ResponseEntity.ok(history);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteMaintenanceHistory(@PathVariable Long id) {
        maintenanceService.deleteMaintenanceHistory(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Xóa lịch sử bảo trì thành công");
        return ResponseEntity.ok(response);
    }
}



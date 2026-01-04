package com.apigateway.controller;

import com.apigateway.dto.*;
import com.apigateway.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<List<InventoryDTO>> getAllInventories() {
        List<InventoryDTO> inventories = inventoryService.getAllInventories();
        return ResponseEntity.ok(inventories);
    }

    @GetMapping("/machine/{machineId}")
    public ResponseEntity<List<InventoryDTO>> getInventoriesByMachine(@PathVariable Long machineId) {
        List<InventoryDTO> inventories = inventoryService.getInventoriesByMachine(machineId);
        return ResponseEntity.ok(inventories);
    }

    @GetMapping("/machine/{machineId}/product/{productId}")
    public ResponseEntity<InventoryDTO> getInventory(
            @PathVariable Long machineId,
            @PathVariable Long productId) {
        InventoryDTO inventory = inventoryService.getInventory(machineId, productId);
        return ResponseEntity.ok(inventory);
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryDTO>> getLowStockItems() {
        List<InventoryDTO> inventories = inventoryService.getLowStockItems();
        return ResponseEntity.ok(inventories);
    }

    @GetMapping("/low-stock/machine/{machineId}")
    public ResponseEntity<List<InventoryDTO>> getLowStockItemsByMachine(@PathVariable Long machineId) {
        List<InventoryDTO> inventories = inventoryService.getLowStockItemsByMachine(machineId);
        return ResponseEntity.ok(inventories);
    }

    @PostMapping("/stock-in")
    public ResponseEntity<InventoryDTO> stockIn(@Valid @RequestBody StockInRequest request) {
        InventoryDTO inventory = inventoryService.stockIn(request);
        return ResponseEntity.ok(inventory);
    }

    @PutMapping("/machine/{machineId}/product/{productId}/threshold")
    public ResponseEntity<InventoryDTO> updateThreshold(
            @PathVariable Long machineId,
            @PathVariable Long productId,
            @RequestParam Integer threshold) {
        InventoryDTO inventory = inventoryService.updateThreshold(machineId, productId, threshold);
        return ResponseEntity.ok(inventory);
    }

    @GetMapping("/machine/{machineId}/report")
    public ResponseEntity<InventoryReportDTO> generateReport(@PathVariable Long machineId) {
        InventoryReportDTO report = inventoryService.generateReport(machineId);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/machine/{machineId}/history")
    public ResponseEntity<List<InventoryHistoryDTO>> getInventoryHistory(@PathVariable Long machineId) {
        List<InventoryHistoryDTO> history = inventoryService.getInventoryHistory(machineId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/machine/{machineId}/history/range")
    public ResponseEntity<List<InventoryHistoryDTO>> getInventoryHistoryByDateRange(
            @PathVariable Long machineId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<InventoryHistoryDTO> history = inventoryService.getInventoryHistoryByDateRange(
                machineId, startDate, endDate);
        return ResponseEntity.ok(history);
    }
}



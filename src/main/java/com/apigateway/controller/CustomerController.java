package com.apigateway.controller;

import com.apigateway.dto.InventoryDTO;
import com.apigateway.dto.ProductDTO;
import com.apigateway.model.ProductStatus;
import com.apigateway.service.InventoryService;
import com.apigateway.service.MachineService;
import com.apigateway.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CustomerController {

    private final InventoryService inventoryService;
    private final MachineService machineService;
    private final ProductService productService;

    /**
     * Lấy danh sách sản phẩm có sẵn trong máy (có tồn kho > 0 và status = CON_HANG)
     */
    @GetMapping("/machine/{machineId}/products")
    public ResponseEntity<List<Map<String, Object>>> getAvailableProducts(@PathVariable Long machineId) {
        try {
            List<InventoryDTO> inventories = inventoryService.getInventoriesByMachine(machineId);
            
            List<Map<String, Object>> products = inventories.stream()
                    .filter(inv -> inv != null)
                    .filter(inv -> inv.getQuantity() != null && inv.getQuantity() > 0)
                    .filter(inv -> inv.getProduct() != null)
                    .filter(inv -> {
                        ProductDTO product = inv.getProduct();
                        if (product.getStatus() == null) return false;
                        // Check if status is CON_HANG
                        return product.getStatus() == ProductStatus.CON_HANG;
                    })
                .map(inv -> {
                    Map<String, Object> productMap = new HashMap<>();
                    ProductDTO product = inv.getProduct();
                    // Lấy giá hiện tại (có thể thay đổi theo khung giờ)
                    Double currentPrice = productService.getCurrentPrice(product.getId());
                    
                    productMap.put("id", product.getId());
                    productMap.put("name", product.getName());
                    productMap.put("category", product.getCategory());
                    productMap.put("basePrice", currentPrice); // Sử dụng giá hiện tại
                    productMap.put("currentPrice", currentPrice);
                    productMap.put("imageUrl", product.getImageUrl());
                    productMap.put("quantity", inv.getQuantity());
                    productMap.put("available", inv.getQuantity() > 0);
                    return productMap;
                })
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            // Return empty list instead of throwing exception
            return ResponseEntity.ok(List.of());
        }
    }

    /**
     * Lấy thông tin máy
     */
    @GetMapping("/machine/{machineId}")
    public ResponseEntity<Map<String, Object>> getMachineInfo(@PathVariable Long machineId) {
        try {
            var machine = machineService.getMachineById(machineId);
            Map<String, Object> info = new HashMap<>();
            info.put("id", machine.getId());
            info.put("code", machine.getCode());
            info.put("name", machine.getName());
            info.put("location", machine.getLocation());
            info.put("isOnline", machine.getIsOnline());
            return ResponseEntity.ok(info);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Không tìm thấy máy với ID: " + machineId);
            error.put("message", e.getMessage());
            return ResponseEntity.status(404).body(error);
        }
    }
}


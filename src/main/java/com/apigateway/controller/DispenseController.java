package com.apigateway.controller;

import com.apigateway.dto.DispenseRequest;
import com.apigateway.dto.DispenseResponse;
import com.apigateway.dto.DispenseItemResponse;
import com.apigateway.service.DispenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dispense")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DispenseController {

    private final DispenseService dispenseService;

    @PostMapping
    public ResponseEntity<DispenseResponse> dispenseOrder(@Valid @RequestBody DispenseRequest request) {
        DispenseResponse response = dispenseService.dispenseOrder(request.getOrderId(), request.getSimulate());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/simulate/{orderId}")
    public ResponseEntity<DispenseResponse> simulateDispense(@PathVariable Long orderId) {
        DispenseResponse response = dispenseService.dispenseOrder(orderId, true);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history/{orderId}")
    public ResponseEntity<List<DispenseItemResponse>> getDispenseHistory(@PathVariable Long orderId) {
        List<DispenseItemResponse> history = dispenseService.getDispenseHistory(orderId);
        return ResponseEntity.ok(history);
    }
}



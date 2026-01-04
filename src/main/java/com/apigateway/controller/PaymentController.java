package com.apigateway.controller;

import com.apigateway.dto.PayOSPaymentRequest;
import com.apigateway.dto.PaymentTransactionDTO;
import com.apigateway.model.PaymentTransaction;
import com.apigateway.model.PaymentTransactionStatus;
import com.apigateway.service.OrderService;
import com.apigateway.service.PayOSService;
import com.apigateway.service.PaymentTransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PayOSService payOSService;
    private final PaymentTransactionService paymentTransactionService;
    private final OrderService orderService;

    @PostMapping("/create-qr")
    public ResponseEntity<?> createQRPayment(@Valid @RequestBody PayOSPaymentRequest request) {
        try {
            PaymentTransaction transaction = payOSService.createPayment(request);
            PaymentTransactionDTO dto = convertToDTO(transaction);
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Không thể tạo mã QR thanh toán");
            error.put("message", e.getMessage());
            error.put("details", e.getClass().getSimpleName());
            return ResponseEntity.status(500).body(error);
        }
    }

    @GetMapping("/status/{orderId}")
    public ResponseEntity<PaymentTransactionDTO> getPaymentStatus(@PathVariable Long orderId) {
        PaymentTransaction transaction = payOSService.getPaymentStatus(orderId);
        PaymentTransactionDTO dto = convertToDTO(transaction);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/webhook")
    public ResponseEntity<Map<String, String>> handleWebhook(@RequestBody String webhookData) {
        try {
            payOSService.handleWebhook(webhookData);
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Webhook processed successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<PaymentTransactionDTO>> getAllTransactions() {
        List<PaymentTransactionDTO> transactions = paymentTransactionService.getAllTransactions();
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions/{id}")
    public ResponseEntity<PaymentTransactionDTO> getTransactionById(@PathVariable Long id) {
        PaymentTransactionDTO transaction = paymentTransactionService.getTransactionById(id);
        return ResponseEntity.ok(transaction);
    }

    @GetMapping("/transactions/range")
    public ResponseEntity<List<PaymentTransactionDTO>> getTransactionsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<PaymentTransactionDTO> transactions = paymentTransactionService.getTransactionsByDateRange(startDate, endDate);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions/status/{status}")
    public ResponseEntity<List<PaymentTransactionDTO>> getTransactionsByStatus(@PathVariable PaymentTransactionStatus status) {
        List<PaymentTransactionDTO> transactions = paymentTransactionService.getTransactionsByStatus(status);
        return ResponseEntity.ok(transactions);
    }

    private PaymentTransactionDTO convertToDTO(PaymentTransaction transaction) {
        PaymentTransactionDTO dto = new PaymentTransactionDTO();
        dto.setId(transaction.getId());
        dto.setOrder(orderService.getOrderById(transaction.getOrder().getId()));
        dto.setPayosCode(transaction.getPayosCode());
        dto.setQrCode(transaction.getQrCode());
        dto.setCheckoutUrl(transaction.getCheckoutUrl());
        dto.setStatus(transaction.getStatus());
        dto.setAmount(transaction.getAmount());
        dto.setDescription(transaction.getDescription());
        dto.setCreatedAt(transaction.getCreatedAt());
        dto.setUpdatedAt(transaction.getUpdatedAt());
        dto.setExpiredAt(transaction.getExpiredAt());
        dto.setPaidAt(transaction.getPaidAt());
        dto.setIsExpired(transaction.isExpired());
        return dto;
    }
}


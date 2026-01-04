package com.apigateway.service;

import com.apigateway.dto.PaymentTransactionDTO;
import com.apigateway.model.PaymentTransaction;
import com.apigateway.model.PaymentTransactionStatus;
import com.apigateway.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentTransactionService {

    private final PaymentTransactionRepository paymentTransactionRepository;
    private final OrderService orderService;

    @Transactional(readOnly = true)
    public List<PaymentTransactionDTO> getAllTransactions() {
        return paymentTransactionRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PaymentTransactionDTO getTransactionById(Long id) {
        PaymentTransaction transaction = paymentTransactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch với ID: " + id));
        return convertToDTO(transaction);
    }

    @Transactional(readOnly = true)
    public List<PaymentTransactionDTO> getTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return paymentTransactionRepository.findByDateRange(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PaymentTransactionDTO> getTransactionsByStatus(PaymentTransactionStatus status) {
        return paymentTransactionRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void cancelExpiredTransactions() {
        List<PaymentTransaction> expiredTransactions = paymentTransactionRepository.findExpiredTransactions(LocalDateTime.now());
        
        for (PaymentTransaction transaction : expiredTransactions) {
            if (transaction.getStatus() == PaymentTransactionStatus.PENDING) {
                transaction.setStatus(PaymentTransactionStatus.EXPIRED);
                paymentTransactionRepository.save(transaction);

                // Hủy đơn hàng nếu chưa thanh toán
                try {
                    if (transaction.getOrder().getPaymentStatus() == com.apigateway.model.PaymentStatus.PENDING) {
                        orderService.cancelOrder(transaction.getOrder().getId());
                    }
                } catch (Exception e) {
                    // Log error but continue processing
                    System.err.println("Error cancelling order: " + e.getMessage());
                }
            }
        }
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



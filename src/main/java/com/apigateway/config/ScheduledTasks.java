package com.apigateway.config;

import com.apigateway.service.NotificationService;
import com.apigateway.service.PaymentTransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ScheduledTasks {

    private final PaymentTransactionService paymentTransactionService;
    private final NotificationService notificationService;

    // Chạy mỗi phút để kiểm tra và hủy các đơn hàng hết hạn
    @Scheduled(fixedRate = 60000) // 60000 milliseconds = 1 minute
    public void cancelExpiredOrders() {
        log.info("Checking for expired payment transactions...");
        try {
            paymentTransactionService.cancelExpiredTransactions();
        } catch (Exception e) {
            log.error("Error cancelling expired transactions", e);
        }
    }

    // Chạy mỗi 5 phút để kiểm tra cảnh báo tồn kho thấp
    @Scheduled(fixedRate = 300000) // 300000 milliseconds = 5 minutes
    public void checkLowStockAlerts() {
        log.info("Checking for low stock alerts...");
        try {
            notificationService.checkLowStockAlerts();
        } catch (Exception e) {
            log.error("Error checking low stock alerts", e);
        }
    }

    // Chạy mỗi 2 phút để kiểm tra máy offline
    @Scheduled(fixedRate = 120000) // 120000 milliseconds = 2 minutes
    public void checkMachineOfflineAlerts() {
        log.info("Checking for offline machines...");
        try {
            notificationService.checkMachineOfflineAlerts();
        } catch (Exception e) {
            log.error("Error checking machine offline alerts", e);
        }
    }

    // Chạy mỗi 5 phút để kiểm tra nhiệt độ cao
    @Scheduled(fixedRate = 300000) // 300000 milliseconds = 5 minutes
    public void checkHighTemperatureAlerts() {
        log.info("Checking for high temperature alerts...");
        try {
            notificationService.checkHighTemperatureAlerts();
        } catch (Exception e) {
            log.error("Error checking high temperature alerts", e);
        }
    }
}


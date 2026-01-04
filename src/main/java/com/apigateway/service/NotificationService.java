package com.apigateway.service;

import com.apigateway.dto.NotificationDTO;
import com.apigateway.model.*;
import com.apigateway.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final InventoryRepository inventoryRepository;
    private final MachineRepository machineRepository;
    private final OrderService orderService;
    private final ProductService productService;
    private final MachineService machineService;

    @Transactional
    public Notification createNotification(NotificationType type, AlertSeverity severity,
                                         String title, String message,
                                         Machine machine, Product product, Order order) {
        Notification notification = new Notification();
        notification.setType(type);
        notification.setSeverity(severity);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setMachine(machine);
        notification.setProduct(product);
        notification.setOrder(order);
        notification.setIsRead(false);
        notification.setIsResolved(false);

        return notificationRepository.save(notification);
    }

    @Transactional
    public void checkLowStockAlerts() {
        List<Inventory> lowStockItems = inventoryRepository.findLowStockItems();
        
        for (Inventory inventory : lowStockItems) {
            // Kiểm tra xem đã có cảnh báo chưa (tránh spam)
            List<Notification> existingAlerts = notificationRepository.findByType(NotificationType.LOW_STOCK)
                    .stream()
                    .filter(n -> !n.getIsResolved() && 
                                n.getProduct() != null && 
                                n.getProduct().getId().equals(inventory.getProduct().getId()) &&
                                n.getMachine() != null &&
                                n.getMachine().getId().equals(inventory.getMachine().getId()))
                    .collect(Collectors.toList());

            if (existingAlerts.isEmpty()) {
                String title = "Cảnh báo tồn kho thấp";
                String message = String.format("Sản phẩm %s tại máy %s chỉ còn %d sản phẩm (ngưỡng: %d)",
                        inventory.getProduct().getName(),
                        inventory.getMachine().getName(),
                        inventory.getQuantity(),
                        inventory.getThreshold());

                createNotification(NotificationType.LOW_STOCK, AlertSeverity.WARNING,
                        title, message, inventory.getMachine(), inventory.getProduct(), null);
            }
        }
    }

    @Transactional
    public void checkMachineOfflineAlerts() {
        List<Machine> machines = machineRepository.findAll();
        
        for (Machine machine : machines) {
            if (machine.getStatus() && (machine.getIsOnline() == null || !machine.getIsOnline())) {
                // Kiểm tra xem đã có cảnh báo chưa
                List<Notification> existingAlerts = notificationRepository.findByType(NotificationType.MACHINE_OFFLINE)
                        .stream()
                        .filter(n -> !n.getIsResolved() && 
                                    n.getMachine() != null && 
                                    n.getMachine().getId().equals(machine.getId()))
                        .collect(Collectors.toList());

                if (existingAlerts.isEmpty()) {
                    String title = "Máy offline";
                    String message = String.format("Máy %s (%s) đang offline", machine.getName(), machine.getCode());

                    createNotification(NotificationType.MACHINE_OFFLINE, AlertSeverity.WARNING,
                            title, message, machine, null, null);
                }
            }
        }
    }

    @Transactional
    public void checkHighTemperatureAlerts() {
        List<Machine> machines = machineRepository.findAll();
        double temperatureThreshold = 8.0; // Nhiệt độ cảnh báo (°C)

        for (Machine machine : machines) {
            if (machine.getTemperature() != null && machine.getTemperature() > temperatureThreshold) {
                // Kiểm tra xem đã có cảnh báo chưa
                List<Notification> existingAlerts = notificationRepository.findByType(NotificationType.HIGH_TEMPERATURE)
                        .stream()
                        .filter(n -> !n.getIsResolved() && 
                                    n.getMachine() != null && 
                                    n.getMachine().getId().equals(machine.getId()))
                        .collect(Collectors.toList());

                if (existingAlerts.isEmpty()) {
                    String title = "Nhiệt độ cao";
                    String message = String.format("Máy %s có nhiệt độ cao: %.1f°C (ngưỡng: %.1f°C)",
                            machine.getName(), machine.getTemperature(), temperatureThreshold);

                    createNotification(NotificationType.HIGH_TEMPERATURE, AlertSeverity.ERROR,
                            title, message, machine, null, null);
                }
            }
        }
    }

    @Transactional
    public void checkDispenseFailures() {
        // Kiểm tra các đơn hàng xả hàng thất bại
        // Logic này có thể được gọi từ DispenseService khi xả hàng thất bại
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> getAllNotifications() {
        return notificationRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> getUnreadNotifications() {
        return notificationRepository.findUnreadNotifications().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> getUnresolvedNotifications() {
        return notificationRepository.findUnresolvedNotifications().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public NotificationDTO markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông báo với ID: " + id));
        notification.setIsRead(true);
        Notification updated = notificationRepository.save(notification);
        return convertToDTO(updated);
    }

    @Transactional
    public NotificationDTO markAsResolved(Long id, String resolvedBy) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông báo với ID: " + id));
        notification.setIsResolved(true);
        notification.setResolvedAt(LocalDateTime.now());
        notification.setResolvedBy(resolvedBy);
        Notification updated = notificationRepository.save(notification);
        return convertToDTO(updated);
    }

    @Transactional(readOnly = true)
    public Long getUnreadCount() {
        return notificationRepository.countUnreadNotifications();
    }

    private NotificationDTO convertToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setType(notification.getType());
        dto.setSeverity(notification.getSeverity());
        dto.setTitle(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setIsRead(notification.getIsRead());
        dto.setIsResolved(notification.getIsResolved());
        dto.setResolvedAt(notification.getResolvedAt());
        dto.setResolvedBy(notification.getResolvedBy());
        dto.setCreatedAt(notification.getCreatedAt());

        if (notification.getMachine() != null) {
            dto.setMachine(machineService.getMachineById(notification.getMachine().getId()));
        }
        if (notification.getProduct() != null) {
            dto.setProduct(productService.getProductById(notification.getProduct().getId()));
        }
        if (notification.getOrder() != null) {
            dto.setOrder(orderService.getOrderById(notification.getOrder().getId()));
        }

        return dto;
    }
}



package com.apigateway.service;

import com.apigateway.dto.*;
import com.apigateway.model.*;
import com.apigateway.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DispenseService {

    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final MachineRepository machineRepository;
    private final DispenseLogRepository dispenseLogRepository;
    private final InventoryHistoryRepository inventoryHistoryRepository;
    private final ProductService productService;

    @Transactional
    public DispenseResponse dispenseOrder(Long orderId, boolean simulate) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + orderId));

        // Kiểm tra trạng thái đơn hàng
        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new RuntimeException("Đơn hàng chưa thanh toán, không thể xả hàng");
        }

        if (order.getOrderStatus() == OrderStatus.DISPENSED || order.getOrderStatus() == OrderStatus.COMPLETED) {
            throw new RuntimeException("Đơn hàng đã được xả hàng");
        }

        Machine machine = order.getMachine();
        DispenseResponse response = new DispenseResponse();
        response.setOrderId(order.getId());
        response.setOrderCode(order.getOrderCode());
        response.setStartedAt(LocalDateTime.now());
        response.setItems(new ArrayList<>());

        int successCount = 0;
        int failedCount = 0;

        // Xử lý từng item trong đơn hàng
        for (OrderItem item : order.getOrderItems()) {
            DispenseItemResponse itemResponse = new DispenseItemResponse();
            itemResponse.setProduct(productService.getProductById(item.getProduct().getId()));
            itemResponse.setSlotCode(item.getSlotCode());
            itemResponse.setQuantity(item.getQuantity());
            itemResponse.setStartedAt(LocalDateTime.now());

            try {
                // Tạo dispense log
                DispenseLog dispenseLog = new DispenseLog();
                dispenseLog.setOrder(order);
                dispenseLog.setMachine(machine);
                dispenseLog.setProduct(item.getProduct());
                dispenseLog.setSlotCode(item.getSlotCode());
                dispenseLog.setQuantity(item.getQuantity());
                dispenseLog.setStatus(DispenseStatus.DISPENSING);
                dispenseLog = dispenseLogRepository.save(dispenseLog);

                if (simulate) {
                    // Mô phỏng xả hàng (delay 2-3 giây)
                    Thread.sleep(2000 + (long)(Math.random() * 1000));
                    itemResponse.setStatus(DispenseStatus.SUCCESS);
                    itemResponse.setMessage("Xả hàng thành công (mô phỏng)");
                    itemResponse.setAnimationDuration(3);
                    dispenseLog.setStatus(DispenseStatus.SUCCESS);
                    dispenseLog.setMessage("Xả hàng thành công (mô phỏng)");
                    successCount++;
                } else {
                    // Gửi lệnh xả hàng đến máy thực tế
                    boolean dispenseResult = sendDispenseCommandToMachine(machine, item.getProduct(), item.getSlotCode(), item.getQuantity());
                    
                    if (dispenseResult) {
                        itemResponse.setStatus(DispenseStatus.SUCCESS);
                        itemResponse.setMessage("Xả hàng thành công");
                        itemResponse.setAnimationDuration(3);
                        dispenseLog.setStatus(DispenseStatus.SUCCESS);
                        dispenseLog.setMessage("Xả hàng thành công");
                        successCount++;
                    } else {
                        itemResponse.setStatus(DispenseStatus.FAILED);
                        itemResponse.setMessage("Xả hàng thất bại");
                        dispenseLog.setStatus(DispenseStatus.FAILED);
                        dispenseLog.setMessage("Xả hàng thất bại - Không thể kết nối đến máy");
                        failedCount++;
                    }
                }

                // Cập nhật tồn kho nếu xả hàng thành công
                if (itemResponse.getStatus() == DispenseStatus.SUCCESS) {
                    updateInventory(machine, item.getProduct(), item.getQuantity());
                }

                dispenseLog.setCompletedAt(LocalDateTime.now());
                dispenseLogRepository.save(dispenseLog);
                itemResponse.setCompletedAt(LocalDateTime.now());
                itemResponse.setId(dispenseLog.getId());

            } catch (Exception e) {
                log.error("Error dispensing item", e);
                itemResponse.setStatus(DispenseStatus.FAILED);
                itemResponse.setMessage("Lỗi: " + e.getMessage());
                failedCount++;
            }

            response.getItems().add(itemResponse);
        }

        // Cập nhật trạng thái đơn hàng
        if (successCount > 0 && failedCount == 0) {
            order.setOrderStatus(OrderStatus.DISPENSED);
            response.setOverallStatus(DispenseStatus.SUCCESS);
            response.setMessage("Xả hàng thành công cho tất cả sản phẩm");
        } else if (successCount > 0 && failedCount > 0) {
            order.setOrderStatus(OrderStatus.DISPENSED);
            response.setOverallStatus(DispenseStatus.SUCCESS);
            response.setMessage(String.format("Xả hàng thành công %d/%d sản phẩm", successCount, response.getItems().size()));
        } else {
            response.setOverallStatus(DispenseStatus.FAILED);
            response.setMessage("Xả hàng thất bại cho tất cả sản phẩm");
        }

        response.setTotalItems(response.getItems().size());
        response.setSuccessItems(successCount);
        response.setFailedItems(failedCount);
        response.setCompletedAt(LocalDateTime.now());
        orderRepository.save(order);

        return response;
    }

    @Transactional
    private void updateInventory(Machine machine, Product product, Integer quantity) {
        Inventory inventory = inventoryRepository.findByMachineAndProduct(machine, product)
                .orElse(null);

        if (inventory != null) {
            int currentQuantity = inventory.getQuantity();
            int newQuantity = Math.max(0, currentQuantity - quantity);
            inventory.setQuantity(newQuantity);
            inventoryRepository.save(inventory);

            // Lưu lịch sử xuất hàng
            InventoryHistory history = new InventoryHistory();
            history.setMachine(machine);
            history.setProduct(product);
            history.setType(InventoryHistoryType.OUT);
            history.setQuantity(quantity);
            history.setQuantityBefore(currentQuantity);
            history.setQuantityAfter(newQuantity);
            history.setNote("Xuất hàng tự động sau thanh toán");
            history.setCreatedBy("SYSTEM");
            inventoryHistoryRepository.save(history);
        }
    }

    private boolean sendDispenseCommandToMachine(Machine machine, Product product, String slotCode, Integer quantity) {
        // TODO: Tích hợp với API của máy bán hàng thực tế
        // Hiện tại mô phỏng bằng cách kiểm tra máy có online không
        
        if (machine.getIsOnline() == null || !machine.getIsOnline()) {
            log.warn("Machine {} is offline, cannot dispense", machine.getCode());
            return false;
        }

        // Giả lập gửi lệnh đến máy
        // Trong thực tế, đây sẽ là HTTP request hoặc MQTT message đến máy
        log.info("Sending dispense command to machine {}: Product {}, Slot {}, Quantity {}", 
                machine.getCode(), product.getName(), slotCode, quantity);

        // Mô phỏng delay khi gửi lệnh
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Giả lập 95% thành công
        return Math.random() > 0.05;
    }

    @Transactional(readOnly = true)
    public List<DispenseItemResponse> getDispenseHistory(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + orderId));

        List<DispenseLog> logs = dispenseLogRepository.findByOrder(order);
        return logs.stream()
                .map(this::convertToItemResponse)
                .collect(Collectors.toList());
    }

    private DispenseItemResponse convertToItemResponse(DispenseLog log) {
        DispenseItemResponse response = new DispenseItemResponse();
        response.setId(log.getId());
        response.setProduct(productService.getProductById(log.getProduct().getId()));
        response.setSlotCode(log.getSlotCode());
        response.setQuantity(log.getQuantity());
        response.setStatus(log.getStatus());
        response.setMessage(log.getMessage());
        response.setStartedAt(log.getCreatedAt());
        response.setCompletedAt(log.getCompletedAt());
        response.setAnimationDuration(3);
        return response;
    }
}



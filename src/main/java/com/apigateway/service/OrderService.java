package com.apigateway.service;

import com.apigateway.dto.*;
import com.apigateway.model.*;
import com.apigateway.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final MachineRepository machineRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    @Transactional(readOnly = true)
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + id));
        return convertToDTO(order);
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderByCode(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với mã: " + orderCode));
        return convertToDTO(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByStatus(OrderStatus orderStatus) {
        return orderRepository.findByOrderStatus(orderStatus).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByPaymentStatus(PaymentStatus paymentStatus) {
        return orderRepository.findByPaymentStatus(paymentStatus).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByMachine(Long machineId) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));
        return orderRepository.findByMachine(machine).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByDateRange(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByMachineAndDateRange(Long machineId, LocalDateTime startDate, LocalDateTime endDate) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));
        return orderRepository.findByMachineAndDateRange(machine, startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByStatusAndDateRange(OrderStatus orderStatus, LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByOrderStatusAndDateRange(orderStatus, startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderDTO createOrder(OrderRequest request) {
        Machine machine = machineRepository.findById(request.getMachineId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + request.getMachineId()));

        Order order = new Order();
        order.setMachine(machine);
        order.setPaymentMethod(request.getPaymentMethod());
        order.setPaymentStatus(request.getPaymentStatus());
        order.setCustomerName(request.getCustomerName());
        order.setCustomerPhone(request.getCustomerPhone());
        order.setNote(request.getNote());
        order.setOrderStatus(OrderStatus.PENDING);

        double totalAmount = 0.0;

        // Tạo order items và tính tổng tiền
        for (OrderItemRequest itemRequest : request.getOrderItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + itemRequest.getProductId()));

            // Lấy giá hiện tại (có thể theo khung giờ)
            Double currentPrice = productService.getCurrentPrice(product.getId());

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setUnitPrice(currentPrice);
            orderItem.setTotalPrice(currentPrice * itemRequest.getQuantity());
            orderItem.setSlotCode(itemRequest.getSlotCode());

            order.addOrderItem(orderItem);
            totalAmount += orderItem.getTotalPrice();
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);
        return convertToDTO(savedOrder);
    }

    @Transactional
    public OrderDTO cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + id));

        if (!order.canBeCancelled()) {
            throw new RuntimeException("Không thể hủy đơn hàng này. Đơn hàng đã thanh toán hoặc đã hoàn thành.");
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        Order cancelledOrder = orderRepository.save(order);
        return convertToDTO(cancelledOrder);
    }

    @Transactional
    public OrderDTO updateOrderStatus(Long id, OrderStatus orderStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + id));

        order.setOrderStatus(orderStatus);
        Order updatedOrder = orderRepository.save(order);
        return convertToDTO(updatedOrder);
    }

    @Transactional
    public OrderDTO updatePaymentStatus(Long id, PaymentStatus paymentStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + id));

        order.setPaymentStatus(paymentStatus);
        if (paymentStatus == PaymentStatus.PAID && order.getOrderStatus() == OrderStatus.PENDING) {
            order.setOrderStatus(OrderStatus.PROCESSING);
        }
        Order updatedOrder = orderRepository.save(order);
        return convertToDTO(updatedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> filterOrders(Long machineId, OrderStatus orderStatus, 
                                       PaymentStatus paymentStatus, 
                                       LocalDateTime startDate, LocalDateTime endDate) {
        // Nếu có đầy đủ thông tin, tìm chính xác
        if (machineId != null && orderStatus != null && paymentStatus != null && startDate != null && endDate != null) {
            Machine machine = machineRepository.findById(machineId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));
            return orderRepository.findByMachineAndDateRange(machine, startDate, endDate).stream()
                    .filter(o -> o.getOrderStatus() == orderStatus && o.getPaymentStatus() == paymentStatus)
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        }

        // Nếu chỉ có machineId và date range
        if (machineId != null && startDate != null && endDate != null) {
            return getOrdersByMachineAndDateRange(machineId, startDate, endDate);
        }

        // Nếu chỉ có orderStatus và date range
        if (orderStatus != null && startDate != null && endDate != null) {
            return getOrdersByStatusAndDateRange(orderStatus, startDate, endDate);
        }

        // Nếu chỉ có machineId
        if (machineId != null) {
            return getOrdersByMachine(machineId);
        }

        // Nếu chỉ có orderStatus
        if (orderStatus != null) {
            return getOrdersByStatus(orderStatus);
        }

        // Nếu chỉ có paymentStatus
        if (paymentStatus != null) {
            return getOrdersByPaymentStatus(paymentStatus);
        }

        // Mặc định trả về tất cả
        return getAllOrders();
    }

    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderCode(order.getOrderCode());
        dto.setMachine(convertMachineToDTO(order.getMachine()));
        dto.setOrderStatus(order.getOrderStatus());
        dto.setPaymentStatus(order.getPaymentStatus());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setCustomerName(order.getCustomerName());
        dto.setCustomerPhone(order.getCustomerPhone());
        dto.setNote(order.getNote());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        dto.setCompletedAt(order.getCompletedAt());
        dto.setCancelledAt(order.getCancelledAt());

        if (order.getOrderItems() != null) {
            dto.setOrderItems(order.getOrderItems().stream()
                    .map(this::convertItemToDTO)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    private OrderItemDTO convertItemToDTO(OrderItem item) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(item.getId());
        dto.setProduct(productService.getProductById(item.getProduct().getId()));
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setTotalPrice(item.getTotalPrice());
        dto.setSlotCode(item.getSlotCode());
        return dto;
    }

    private MachineDTO convertMachineToDTO(Machine machine) {
        MachineDTO dto = new MachineDTO();
        dto.setId(machine.getId());
        dto.setCode(machine.getCode());
        dto.setName(machine.getName());
        dto.setLocation(machine.getLocation());
        dto.setStatus(machine.getStatus());
        dto.setIsOnline(machine.getIsOnline());
        dto.setLastOnlineAt(machine.getLastOnlineAt());
        dto.setTemperature(machine.getTemperature());
        dto.setLastTemperatureUpdate(machine.getLastTemperatureUpdate());
        dto.setCreatedAt(machine.getCreatedAt());
        dto.setUpdatedAt(machine.getUpdatedAt());
        return dto;
    }
}



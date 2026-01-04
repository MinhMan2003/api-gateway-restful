package com.apigateway.service;

import com.apigateway.dto.*;
import com.apigateway.model.*;
import com.apigateway.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final MachineRepository machineRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    @Transactional(readOnly = true)
    public RevenueReportDTO getRevenueReport(String period, LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        List<Order> orders = orderRepository.findByDateRange(startDateTime, endDateTime);
        
        // Lọc chỉ lấy đơn hàng đã thanh toán
        orders = orders.stream()
                .filter(o -> o.getPaymentStatus() == PaymentStatus.PAID)
                .collect(Collectors.toList());

        RevenueReportDTO report = new RevenueReportDTO();
        report.setPeriod(period);
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalRevenue(orders.stream()
                .mapToDouble(Order::getTotalAmount)
                .sum());
        report.setTotalOrders(orders.size());

        List<RevenueReportDTO.RevenueDataPoint> dataPoints = new ArrayList<>();

        if ("day".equals(period)) {
            // Nhóm theo ngày
            Map<LocalDate, List<Order>> ordersByDate = orders.stream()
                    .collect(Collectors.groupingBy(o -> o.getCreatedAt().toLocalDate()));

            LocalDate current = startDate;
            while (!current.isAfter(endDate)) {
                List<Order> dayOrders = ordersByDate.getOrDefault(current, Collections.emptyList());
                double revenue = dayOrders.stream().mapToDouble(Order::getTotalAmount).sum();
                
                RevenueReportDTO.RevenueDataPoint point = new RevenueReportDTO.RevenueDataPoint();
                point.setLabel(current.toString());
                point.setDate(current);
                point.setRevenue(revenue);
                point.setOrderCount(dayOrders.size());
                dataPoints.add(point);
                
                current = current.plusDays(1);
            }
        } else if ("week".equals(period)) {
            // Nhóm theo tuần
            Map<String, List<Order>> ordersByWeek = new HashMap<>();
            for (Order order : orders) {
                LocalDate orderDate = order.getCreatedAt().toLocalDate();
                String weekKey = getWeekKey(orderDate);
                ordersByWeek.computeIfAbsent(weekKey, k -> new ArrayList<>()).add(order);
            }

            LocalDate current = startDate;
            while (!current.isAfter(endDate)) {
                String weekKey = getWeekKey(current);
                List<Order> weekOrders = ordersByWeek.getOrDefault(weekKey, Collections.emptyList());
                double revenue = weekOrders.stream().mapToDouble(Order::getTotalAmount).sum();
                
                RevenueReportDTO.RevenueDataPoint point = new RevenueReportDTO.RevenueDataPoint();
                point.setLabel("Tuần " + weekKey);
                point.setDate(current);
                point.setRevenue(revenue);
                point.setOrderCount(weekOrders.size());
                dataPoints.add(point);
                
                current = current.plusWeeks(1);
            }
        } else if ("month".equals(period)) {
            // Nhóm theo tháng
            Map<String, List<Order>> ordersByMonth = orders.stream()
                    .collect(Collectors.groupingBy(o -> 
                        o.getCreatedAt().getYear() + "-" + String.format("%02d", o.getCreatedAt().getMonthValue())));

            LocalDate current = startDate.withDayOfMonth(1);
            while (!current.isAfter(endDate)) {
                String monthKey = current.getYear() + "-" + String.format("%02d", current.getMonthValue());
                List<Order> monthOrders = ordersByMonth.getOrDefault(monthKey, Collections.emptyList());
                double revenue = monthOrders.stream().mapToDouble(Order::getTotalAmount).sum();
                
                RevenueReportDTO.RevenueDataPoint point = new RevenueReportDTO.RevenueDataPoint();
                point.setLabel(current.getMonth().toString() + " " + current.getYear());
                point.setDate(current);
                point.setRevenue(revenue);
                point.setOrderCount(monthOrders.size());
                dataPoints.add(point);
                
                current = current.plusMonths(1);
            }
        }

        report.setDataPoints(dataPoints);
        return report;
    }

    @Transactional(readOnly = true)
    public List<TopProductDTO> getTopProducts(int limit, LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        List<Order> orders = orderRepository.findByDateRange(startDateTime, endDateTime);
        orders = orders.stream()
                .filter(o -> o.getPaymentStatus() == PaymentStatus.PAID)
                .collect(Collectors.toList());

        // Tính toán thống kê theo sản phẩm
        Map<Long, ProductStats> productStatsMap = new HashMap<>();

        for (Order order : orders) {
            for (OrderItem item : order.getOrderItems()) {
                Long productId = item.getProduct().getId();
                ProductStats stats = productStatsMap.computeIfAbsent(productId, k -> new ProductStats());
                stats.product = item.getProduct();
                stats.totalQuantity += item.getQuantity();
                stats.totalRevenue += item.getTotalPrice();
                stats.orderCount++;
            }
        }

        return productStatsMap.values().stream()
                .sorted((a, b) -> Long.compare(b.totalQuantity, a.totalQuantity))
                .limit(limit)
                .map(stats -> {
                    TopProductDTO dto = new TopProductDTO();
                    dto.setProduct(productService.getProductById(stats.product.getId()));
                    dto.setTotalQuantity(stats.totalQuantity);
                    dto.setTotalRevenue(stats.totalRevenue);
                    dto.setOrderCount(stats.orderCount);
                    dto.setAveragePrice(stats.totalRevenue / stats.totalQuantity);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MachineRevenueDTO> getMachineRevenue(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        List<Machine> machines = machineRepository.findAll();
        List<MachineRevenueDTO> results = new ArrayList<>();

        for (Machine machine : machines) {
            List<Order> machineOrders = orderRepository.findByMachineAndDateRange(machine, startDateTime, endDateTime);
            
            MachineRevenueDTO dto = new MachineRevenueDTO();
            dto.setMachine(convertMachineToDTO(machine));
            
            double totalRevenue = machineOrders.stream()
                    .filter(o -> o.getPaymentStatus() == PaymentStatus.PAID)
                    .mapToDouble(Order::getTotalAmount)
                    .sum();
            
            int totalOrders = machineOrders.size();
            int successfulOrders = (int) machineOrders.stream()
                    .filter(o -> o.getOrderStatus() == OrderStatus.COMPLETED || 
                               o.getOrderStatus() == OrderStatus.DISPENSED)
                    .count();
            int failedOrders = (int) machineOrders.stream()
                    .filter(o -> o.getOrderStatus() == OrderStatus.CANCELLED)
                    .count();

            dto.setTotalRevenue(totalRevenue);
            dto.setTotalOrders(totalOrders);
            dto.setSuccessfulOrders(successfulOrders);
            dto.setFailedOrders(failedOrders);
            dto.setAverageOrderValue(totalOrders > 0 ? totalRevenue / totalOrders : 0.0);
            
            results.add(dto);
        }

        return results.stream()
                .sorted((a, b) -> Double.compare(b.getTotalRevenue(), a.getTotalRevenue()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderStatisticsDTO getOrderStatistics(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        List<Order> orders = orderRepository.findByDateRange(startDateTime, endDateTime);

        OrderStatisticsDTO stats = new OrderStatisticsDTO();
        stats.setTotalOrders(orders.size());

        int successful = 0;
        int failed = 0;
        int pending = 0;
        Map<String, Integer> byStatus = new HashMap<>();

        for (Order order : orders) {
            OrderStatus status = order.getOrderStatus();
            String statusName = status.name();
            byStatus.put(statusName, byStatus.getOrDefault(statusName, 0) + 1);

            if (status == OrderStatus.COMPLETED || status == OrderStatus.DISPENSED) {
                successful++;
            } else if (status == OrderStatus.CANCELLED) {
                failed++;
            } else {
                pending++;
            }
        }

        stats.setSuccessfulOrders(successful);
        stats.setFailedOrders(failed);
        stats.setPendingOrders(pending);
        stats.setOrdersByStatus(byStatus);
        stats.setSuccessRate(orders.size() > 0 ? (double) successful / orders.size() * 100 : 0.0);
        stats.setFailureRate(orders.size() > 0 ? (double) failed / orders.size() * 100 : 0.0);

        return stats;
    }

    @Transactional(readOnly = true)
    public ConversionRateDTO getConversionRate(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        List<Order> orders = orderRepository.findByDateRange(startDateTime, endDateTime);

        ConversionRateDTO dto = new ConversionRateDTO();
        dto.setTotalOrdersCreated(orders.size());

        int paid = (int) orders.stream()
                .filter(o -> o.getPaymentStatus() == PaymentStatus.PAID)
                .count();
        int dispensed = (int) orders.stream()
                .filter(o -> o.getOrderStatus() == OrderStatus.DISPENSED)
                .count();
        int completed = (int) orders.stream()
                .filter(o -> o.getOrderStatus() == OrderStatus.COMPLETED)
                .count();

        dto.setOrdersPaid(paid);
        dto.setOrdersDispensed(dispensed);
        dto.setOrdersCompleted(completed);

        if (orders.size() > 0) {
            dto.setPaymentConversionRate((double) paid / orders.size() * 100);
            dto.setDispenseConversionRate((double) dispensed / orders.size() * 100);
            dto.setCompletionConversionRate((double) completed / orders.size() * 100);
            dto.setOverallConversionRate((double) completed / orders.size() * 100);
        }

        return dto;
    }

    @Transactional(readOnly = true)
    public ChartDataDTO getRevenueChart(String chartType, String period, LocalDate startDate, LocalDate endDate) {
        RevenueReportDTO report = getRevenueReport(period, startDate, endDate);

        ChartDataDTO chart = new ChartDataDTO();
        chart.setChartType(chartType);
        chart.setTitle("Doanh thu theo " + (period.equals("day") ? "ngày" : period.equals("week") ? "tuần" : "tháng"));

        List<String> labels = report.getDataPoints().stream()
                .map(RevenueReportDTO.RevenueDataPoint::getLabel)
                .collect(Collectors.toList());

        List<Double> revenueData = report.getDataPoints().stream()
                .map(RevenueReportDTO.RevenueDataPoint::getRevenue)
                .collect(Collectors.toList());

        chart.setLabels(labels);

        ChartDataDTO.ChartDataset dataset = new ChartDataDTO.ChartDataset();
        dataset.setLabel("Doanh thu (VNĐ)");
        dataset.setData(revenueData);
        dataset.setBackgroundColor(chartType.equals("bar") ? "rgba(54, 162, 235, 0.5)" : "rgba(54, 162, 235, 0.2)");
        dataset.setBorderColor("rgba(54, 162, 235, 1)");

        chart.getDatasets().add(dataset);

        return chart;
    }

    private String getWeekKey(LocalDate date) {
        int year = date.getYear();
        int week = date.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear());
        return year + "-W" + String.format("%02d", week);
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

    private static class ProductStats {
        Product product;
        long totalQuantity = 0;
        double totalRevenue = 0.0;
        int orderCount = 0;
    }
}



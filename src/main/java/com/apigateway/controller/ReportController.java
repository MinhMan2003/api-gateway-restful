package com.apigateway.controller;

import com.apigateway.dto.*;
import com.apigateway.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/revenue")
    public ResponseEntity<RevenueReportDTO> getRevenueReport(
            @RequestParam String period, // "day", "week", "month"
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        RevenueReportDTO report = reportService.getRevenueReport(period, startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/top-products")
    public ResponseEntity<List<TopProductDTO>> getTopProducts(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<TopProductDTO> products = reportService.getTopProducts(limit, startDate, endDate);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/machine-revenue")
    public ResponseEntity<List<MachineRevenueDTO>> getMachineRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<MachineRevenueDTO> revenue = reportService.getMachineRevenue(startDate, endDate);
        return ResponseEntity.ok(revenue);
    }

    @GetMapping("/order-statistics")
    public ResponseEntity<OrderStatisticsDTO> getOrderStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        OrderStatisticsDTO statistics = reportService.getOrderStatistics(startDate, endDate);
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/conversion-rate")
    public ResponseEntity<ConversionRateDTO> getConversionRate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        ConversionRateDTO conversionRate = reportService.getConversionRate(startDate, endDate);
        return ResponseEntity.ok(conversionRate);
    }

    @GetMapping("/revenue-chart")
    public ResponseEntity<ChartDataDTO> getRevenueChart(
            @RequestParam String chartType, // "line", "bar"
            @RequestParam String period, // "day", "week", "month"
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        ChartDataDTO chart = reportService.getRevenueChart(chartType, period, startDate, endDate);
        return ResponseEntity.ok(chart);
    }
}


package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RevenueReportDTO {
    private String period; // "day", "week", "month"
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalRevenue;
    private Integer totalOrders;
    private List<RevenueDataPoint> dataPoints = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RevenueDataPoint {
        private String label; // Ngày/Tuần/Tháng
        private Double revenue;
        private Integer orderCount;
        private LocalDate date;
    }
}



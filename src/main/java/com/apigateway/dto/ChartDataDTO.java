package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChartDataDTO {
    private String chartType; // "line", "bar"
    private String title;
    private List<String> labels = new ArrayList<>();
    private List<ChartDataset> datasets = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChartDataset {
        private String label;
        private List<Double> data = new ArrayList<>();
        private String backgroundColor;
        private String borderColor;
    }
}



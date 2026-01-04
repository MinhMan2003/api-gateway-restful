package com.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PriceScheduleDTO {
    private Long id;
    private LocalTime startTime;
    private LocalTime endTime;
    private Double price;
    private String description;
}



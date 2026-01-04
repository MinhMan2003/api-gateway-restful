package com.apigateway.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MachineSlotRequest {
    @NotBlank(message = "Mã vị trí không được để trống")
    @Size(max = 10, message = "Mã vị trí không được vượt quá 10 ký tự")
    private String slotCode;

    private Long productId; // Có thể null nếu slot trống

    @NotNull(message = "Vị trí hàng không được để trống")
    private Integer rowPosition;

    @NotNull(message = "Vị trí cột không được để trống")
    private Integer columnPosition;

    private Integer capacity;

    private Boolean isActive = true;
}



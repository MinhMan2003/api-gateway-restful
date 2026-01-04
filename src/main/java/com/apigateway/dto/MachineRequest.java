package com.apigateway.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MachineRequest {
    @NotBlank(message = "Mã máy không được để trống")
    @Size(max = 50, message = "Mã máy không được vượt quá 50 ký tự")
    private String code;

    @NotBlank(message = "Tên máy không được để trống")
    @Size(max = 255, message = "Tên máy không được vượt quá 255 ký tự")
    private String name;

    @Size(max = 255, message = "Vị trí không được vượt quá 255 ký tự")
    private String location;

    private Boolean status = true;
}



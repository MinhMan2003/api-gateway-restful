package com.apigateway.controller;

import com.apigateway.dto.MachineSlotDTO;
import com.apigateway.dto.MachineSlotRequest;
import com.apigateway.service.MachineSlotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/machines/{machineId}/slots")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MachineSlotController {

    private final MachineSlotService machineSlotService;

    @GetMapping
    public ResponseEntity<List<MachineSlotDTO>> getSlotsByMachine(@PathVariable Long machineId) {
        List<MachineSlotDTO> slots = machineSlotService.getSlotsByMachine(machineId);
        return ResponseEntity.ok(slots);
    }

    @GetMapping("/{slotCode}")
    public ResponseEntity<MachineSlotDTO> getSlot(
            @PathVariable Long machineId,
            @PathVariable String slotCode) {
        MachineSlotDTO slot = machineSlotService.getSlot(machineId, slotCode);
        return ResponseEntity.ok(slot);
    }

    @PostMapping
    public ResponseEntity<MachineSlotDTO> createSlot(
            @PathVariable Long machineId,
            @Valid @RequestBody MachineSlotRequest request) {
        MachineSlotDTO slot = machineSlotService.createSlot(machineId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(slot);
    }

    @PutMapping("/{slotCode}")
    public ResponseEntity<MachineSlotDTO> updateSlot(
            @PathVariable Long machineId,
            @PathVariable String slotCode,
            @Valid @RequestBody MachineSlotRequest request) {
        MachineSlotDTO slot = machineSlotService.updateSlot(machineId, slotCode, request);
        return ResponseEntity.ok(slot);
    }

    @DeleteMapping("/{slotCode}")
    public ResponseEntity<Map<String, String>> deleteSlot(
            @PathVariable Long machineId,
            @PathVariable String slotCode) {
        machineSlotService.deleteSlot(machineId, slotCode);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Xóa slot thành công");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{slotCode}/assign-product/{productId}")
    public ResponseEntity<MachineSlotDTO> assignProductToSlot(
            @PathVariable Long machineId,
            @PathVariable String slotCode,
            @PathVariable Long productId) {
        MachineSlotDTO slot = machineSlotService.assignProductToSlot(machineId, slotCode, productId);
        return ResponseEntity.ok(slot);
    }

    @PutMapping("/{slotCode}/remove-product")
    public ResponseEntity<MachineSlotDTO> removeProductFromSlot(
            @PathVariable Long machineId,
            @PathVariable String slotCode) {
        MachineSlotDTO slot = machineSlotService.removeProductFromSlot(machineId, slotCode);
        return ResponseEntity.ok(slot);
    }
}



package com.apigateway.controller;

import com.apigateway.dto.MachineDTO;
import com.apigateway.dto.MachineRequest;
import com.apigateway.dto.MachineStatusUpdateRequest;
import com.apigateway.service.MachineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/machines")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MachineController {

    private final MachineService machineService;

    @GetMapping
    public ResponseEntity<List<MachineDTO>> getAllMachines() {
        List<MachineDTO> machines = machineService.getAllMachines();
        return ResponseEntity.ok(machines);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MachineDTO> getMachineById(@PathVariable Long id) {
        MachineDTO machine = machineService.getMachineById(id);
        return ResponseEntity.ok(machine);
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<MachineDTO> getMachineByCode(@PathVariable String code) {
        MachineDTO machine = machineService.getMachineByCode(code);
        return ResponseEntity.ok(machine);
    }

    @PostMapping
    public ResponseEntity<MachineDTO> createMachine(@Valid @RequestBody MachineRequest request) {
        MachineDTO machine = machineService.createMachine(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(machine);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MachineDTO> updateMachine(
            @PathVariable Long id,
            @Valid @RequestBody MachineRequest request) {
        MachineDTO machine = machineService.updateMachine(id, request);
        return ResponseEntity.ok(machine);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteMachine(@PathVariable Long id) {
        machineService.deleteMachine(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Xóa máy thành công");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<MachineDTO> updateMachineStatus(
            @PathVariable Long id,
            @Valid @RequestBody MachineStatusUpdateRequest request) {
        MachineDTO machine = machineService.updateMachineStatus(id, request);
        return ResponseEntity.ok(machine);
    }

    @GetMapping("/online")
    public ResponseEntity<List<MachineDTO>> getOnlineMachines() {
        List<MachineDTO> machines = machineService.getOnlineMachines();
        return ResponseEntity.ok(machines);
    }

    @GetMapping("/offline")
    public ResponseEntity<List<MachineDTO>> getOfflineMachines() {
        List<MachineDTO> machines = machineService.getOfflineMachines();
        return ResponseEntity.ok(machines);
    }
}


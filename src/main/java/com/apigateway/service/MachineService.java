package com.apigateway.service;

import com.apigateway.dto.MachineDTO;
import com.apigateway.dto.MachineRequest;
import com.apigateway.dto.MachineStatusUpdateRequest;
import com.apigateway.model.Machine;
import com.apigateway.repository.MachineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MachineService {

    private final MachineRepository machineRepository;

    @Transactional(readOnly = true)
    public List<MachineDTO> getAllMachines() {
        return machineRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MachineDTO getMachineById(Long id) {
        Machine machine = machineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + id));
        return convertToDTO(machine);
    }

    @Transactional(readOnly = true)
    public MachineDTO getMachineByCode(String code) {
        Machine machine = machineRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với mã: " + code));
        return convertToDTO(machine);
    }

    @Transactional
    public MachineDTO createMachine(MachineRequest request) {
        if (machineRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Mã máy đã tồn tại: " + request.getCode());
        }

        Machine machine = new Machine();
        machine.setCode(request.getCode());
        machine.setName(request.getName());
        machine.setLocation(request.getLocation());
        machine.setStatus(request.getStatus() != null ? request.getStatus() : true);

        Machine savedMachine = machineRepository.save(machine);
        return convertToDTO(savedMachine);
    }

    @Transactional
    public MachineDTO updateMachine(Long id, MachineRequest request) {
        Machine machine = machineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + id));

        // Kiểm tra mã máy trùng lặp (nếu thay đổi)
        if (!machine.getCode().equals(request.getCode()) && 
            machineRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Mã máy đã tồn tại: " + request.getCode());
        }

        machine.setCode(request.getCode());
        machine.setName(request.getName());
        machine.setLocation(request.getLocation());
        machine.setStatus(request.getStatus() != null ? request.getStatus() : true);

        Machine updatedMachine = machineRepository.save(machine);
        return convertToDTO(updatedMachine);
    }

    @Transactional
    public void deleteMachine(Long id) {
        Machine machine = machineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + id));
        machineRepository.delete(machine);
    }

    @Transactional
    public MachineDTO updateMachineStatus(Long id, MachineStatusUpdateRequest request) {
        Machine machine = machineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + id));

        if (request.getIsOnline() != null) {
            machine.setIsOnline(request.getIsOnline());
            if (request.getIsOnline()) {
                machine.setLastOnlineAt(LocalDateTime.now());
            }
        }

        if (request.getTemperature() != null) {
            machine.setTemperature(request.getTemperature());
            machine.setLastTemperatureUpdate(LocalDateTime.now());
        }

        Machine updatedMachine = machineRepository.save(machine);
        return convertToDTO(updatedMachine);
    }

    @Transactional(readOnly = true)
    public List<MachineDTO> getOnlineMachines() {
        return machineRepository.findAll().stream()
                .filter(Machine::getIsOnline)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MachineDTO> getOfflineMachines() {
        return machineRepository.findAll().stream()
                .filter(m -> !m.getIsOnline())
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private MachineDTO convertToDTO(Machine machine) {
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


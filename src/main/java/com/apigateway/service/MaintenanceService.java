package com.apigateway.service;

import com.apigateway.dto.MaintenanceHistoryDTO;
import com.apigateway.dto.MaintenanceRequest;
import com.apigateway.model.Machine;
import com.apigateway.model.MaintenanceHistory;
import com.apigateway.repository.MachineRepository;
import com.apigateway.repository.MaintenanceHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaintenanceService {

    private final MaintenanceHistoryRepository maintenanceHistoryRepository;
    private final MachineRepository machineRepository;
    private final MachineService machineService;

    @Transactional(readOnly = true)
    public List<MaintenanceHistoryDTO> getAllMaintenanceHistory() {
        return maintenanceHistoryRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MaintenanceHistoryDTO> getMaintenanceHistoryByMachine(Long machineId) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));

        return maintenanceHistoryRepository.findByMachineOrderByMaintenanceDateDesc(machine).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MaintenanceHistoryDTO> getMaintenanceHistoryByDateRange(
            Long machineId, LocalDateTime startDate, LocalDateTime endDate) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));

        return maintenanceHistoryRepository.findByMachineAndDateRange(machine, startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MaintenanceHistoryDTO> getUpcomingMaintenances() {
        return maintenanceHistoryRepository.findUpcomingMaintenances(LocalDateTime.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public MaintenanceHistoryDTO createMaintenanceHistory(Long machineId, MaintenanceRequest request) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));

        MaintenanceHistory history = new MaintenanceHistory();
        history.setMachine(machine);
        history.setMaintenanceType(request.getMaintenanceType());
        history.setDescription(request.getDescription());
        history.setCost(request.getCost());
        history.setPerformedBy(request.getPerformedBy());
        history.setMaintenanceDate(request.getMaintenanceDate());
        history.setNextMaintenanceDate(request.getNextMaintenanceDate());

        MaintenanceHistory savedHistory = maintenanceHistoryRepository.save(history);
        return convertToDTO(savedHistory);
    }

    @Transactional
    public MaintenanceHistoryDTO updateMaintenanceHistory(Long id, MaintenanceRequest request) {
        MaintenanceHistory history = maintenanceHistoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch sử bảo trì với ID: " + id));

        history.setMaintenanceType(request.getMaintenanceType());
        history.setDescription(request.getDescription());
        history.setCost(request.getCost());
        history.setPerformedBy(request.getPerformedBy());
        history.setMaintenanceDate(request.getMaintenanceDate());
        history.setNextMaintenanceDate(request.getNextMaintenanceDate());

        MaintenanceHistory updatedHistory = maintenanceHistoryRepository.save(history);
        return convertToDTO(updatedHistory);
    }

    @Transactional
    public void deleteMaintenanceHistory(Long id) {
        MaintenanceHistory history = maintenanceHistoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch sử bảo trì với ID: " + id));
        maintenanceHistoryRepository.delete(history);
    }

    private MaintenanceHistoryDTO convertToDTO(MaintenanceHistory history) {
        MaintenanceHistoryDTO dto = new MaintenanceHistoryDTO();
        dto.setId(history.getId());
        dto.setMachine(machineService.getMachineById(history.getMachine().getId()));
        dto.setMaintenanceType(history.getMaintenanceType());
        dto.setDescription(history.getDescription());
        dto.setCost(history.getCost());
        dto.setPerformedBy(history.getPerformedBy());
        dto.setMaintenanceDate(history.getMaintenanceDate());
        dto.setNextMaintenanceDate(history.getNextMaintenanceDate());
        dto.setCreatedAt(history.getCreatedAt());
        return dto;
    }
}



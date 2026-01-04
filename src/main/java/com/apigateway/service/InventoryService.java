package com.apigateway.service;

import com.apigateway.dto.*;
import com.apigateway.model.*;
import com.apigateway.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryHistoryRepository historyRepository;
    private final MachineRepository machineRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<InventoryDTO> getAllInventories() {
        return inventoryRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InventoryDTO> getInventoriesByMachine(Long machineId) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));
        
        return inventoryRepository.findByMachine(machine).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InventoryDTO getInventory(Long machineId, Long productId) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + productId));
        
        Inventory inventory = inventoryRepository.findByMachineAndProduct(machine, product)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tồn kho"));
        
        return convertToDTO(inventory);
    }

    @Transactional(readOnly = true)
    public List<InventoryDTO> getLowStockItems() {
        return inventoryRepository.findLowStockItems().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InventoryDTO> getLowStockItemsByMachine(Long machineId) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));
        
        return inventoryRepository.findLowStockItemsByMachine(machine).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public InventoryDTO stockIn(StockInRequest request) {
        Machine machine = machineRepository.findById(request.getMachineId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + request.getMachineId()));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + request.getProductId()));

        // Tìm hoặc tạo inventory
        Inventory inventory = inventoryRepository.findByMachineAndProduct(machine, product)
                .orElseGet(() -> {
                    Inventory newInventory = new Inventory();
                    newInventory.setMachine(machine);
                    newInventory.setProduct(product);
                    newInventory.setQuantity(0);
                    newInventory.setThreshold(10); // Mặc định
                    return newInventory;
                });

        int quantityBefore = inventory.getQuantity();
        int quantityAfter = quantityBefore + request.getQuantity();

        // Cập nhật số lượng
        inventory.setQuantity(quantityAfter);
        inventory.setLastRestockedAt(LocalDateTime.now());

        Inventory savedInventory = inventoryRepository.save(inventory);

        // Lưu lịch sử
        InventoryHistory history = new InventoryHistory();
        history.setMachine(machine);
        history.setProduct(product);
        history.setType(InventoryHistoryType.IN);
        history.setQuantity(request.getQuantity());
        history.setQuantityBefore(quantityBefore);
        history.setQuantityAfter(quantityAfter);
        history.setNote(request.getNote());
        history.setCreatedBy(request.getCreatedBy());
        historyRepository.save(history);

        return convertToDTO(savedInventory);
    }

    @Transactional
    public InventoryDTO updateThreshold(Long machineId, Long productId, Integer threshold) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + productId));

        Inventory inventory = inventoryRepository.findByMachineAndProduct(machine, product)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tồn kho"));

        inventory.setThreshold(threshold);
        Inventory updatedInventory = inventoryRepository.save(inventory);

        return convertToDTO(updatedInventory);
    }

    @Transactional(readOnly = true)
    public InventoryReportDTO generateReport(Long machineId) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));

        List<Inventory> inventories = inventoryRepository.findAllByMachine(machine);
        
        MachineDTO machineDTO = convertMachineToDTO(machine);

        List<InventoryItemDTO> items = inventories.stream()
                .map(inv -> {
                    InventoryItemDTO item = new InventoryItemDTO();
                    item.setProduct(convertProductToDTO(inv.getProduct()));
                    item.setQuantity(inv.getQuantity());
                    item.setThreshold(inv.getThreshold());
                    item.setLowStock(inv.isLowStock());
                    return item;
                })
                .collect(Collectors.toList());

        int lowStockCount = (int) items.stream()
                .filter(InventoryItemDTO::getLowStock)
                .count();

        InventoryReportDTO report = new InventoryReportDTO();
        report.setMachine(machineDTO);
        report.setItems(items);
        report.setTotalItems(items.size());
        report.setLowStockCount(lowStockCount);

        return report;
    }

    @Transactional(readOnly = true)
    public List<InventoryHistoryDTO> getInventoryHistory(Long machineId) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));

        return historyRepository.findByMachineOrderByCreatedAtDesc(machine).stream()
                .map(this::convertHistoryToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InventoryHistoryDTO> getInventoryHistoryByDateRange(Long machineId, LocalDateTime startDate, LocalDateTime endDate) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));

        return historyRepository.findByMachineAndDateRange(machine, startDate, endDate).stream()
                .map(this::convertHistoryToDTO)
                .collect(Collectors.toList());
    }

    private InventoryDTO convertToDTO(Inventory inventory) {
        InventoryDTO dto = new InventoryDTO();
        dto.setId(inventory.getId());
        dto.setMachine(convertMachineToDTO(inventory.getMachine()));
        dto.setProduct(convertProductToDTO(inventory.getProduct()));
        dto.setQuantity(inventory.getQuantity());
        dto.setThreshold(inventory.getThreshold());
        dto.setLowStock(inventory.isLowStock());
        dto.setLastRestockedAt(inventory.getLastRestockedAt());
        dto.setCreatedAt(inventory.getCreatedAt());
        dto.setUpdatedAt(inventory.getUpdatedAt());
        return dto;
    }

    private InventoryHistoryDTO convertHistoryToDTO(InventoryHistory history) {
        InventoryHistoryDTO dto = new InventoryHistoryDTO();
        dto.setId(history.getId());
        dto.setMachine(convertMachineToDTO(history.getMachine()));
        dto.setProduct(convertProductToDTO(history.getProduct()));
        dto.setType(history.getType());
        dto.setQuantity(history.getQuantity());
        dto.setQuantityBefore(history.getQuantityBefore());
        dto.setQuantityAfter(history.getQuantityAfter());
        dto.setNote(history.getNote());
        dto.setCreatedBy(history.getCreatedBy());
        dto.setCreatedAt(history.getCreatedAt());
        return dto;
    }

    private MachineDTO convertMachineToDTO(Machine machine) {
        MachineDTO dto = new MachineDTO();
        dto.setId(machine.getId());
        dto.setCode(machine.getCode());
        dto.setName(machine.getName());
        dto.setLocation(machine.getLocation());
        dto.setStatus(machine.getStatus());
        dto.setCreatedAt(machine.getCreatedAt());
        dto.setUpdatedAt(machine.getUpdatedAt());
        return dto;
    }

    private ProductDTO convertProductToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setCategory(product.getCategory());
        dto.setImageUrl(product.getImageUrl());
        dto.setBasePrice(product.getBasePrice());
        dto.setStatus(product.getStatus());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        return dto;
    }
}


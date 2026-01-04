package com.apigateway.service;

import com.apigateway.dto.MachineSlotDTO;
import com.apigateway.dto.MachineSlotRequest;
import com.apigateway.dto.ProductDTO;
import com.apigateway.model.Machine;
import com.apigateway.model.MachineSlot;
import com.apigateway.model.Product;
import com.apigateway.repository.MachineRepository;
import com.apigateway.repository.MachineSlotRepository;
import com.apigateway.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MachineSlotService {

    private final MachineSlotRepository machineSlotRepository;
    private final MachineRepository machineRepository;
    private final ProductRepository productRepository;
    private final MachineService machineService;

    @Transactional(readOnly = true)
    public List<MachineSlotDTO> getSlotsByMachine(Long machineId) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));

        return machineSlotRepository.findByMachineOrderByPosition(machine).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MachineSlotDTO getSlot(Long machineId, String slotCode) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));

        MachineSlot slot = machineSlotRepository.findByMachineAndSlotCode(machine, slotCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy slot với mã: " + slotCode));

        return convertToDTO(slot);
    }

    @Transactional
    public MachineSlotDTO createSlot(Long machineId, MachineSlotRequest request) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));

        if (machineSlotRepository.existsByMachineAndSlotCode(machine, request.getSlotCode())) {
            throw new RuntimeException("Slot với mã " + request.getSlotCode() + " đã tồn tại trong máy này");
        }

        MachineSlot slot = new MachineSlot();
        slot.setMachine(machine);
        slot.setSlotCode(request.getSlotCode());
        slot.setRowPosition(request.getRowPosition());
        slot.setColumnPosition(request.getColumnPosition());
        slot.setCapacity(request.getCapacity());
        slot.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);

        if (request.getProductId() != null) {
            Product product = productRepository.findById(request.getProductId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + request.getProductId()));
            slot.setProduct(product);
        }

        MachineSlot savedSlot = machineSlotRepository.save(slot);
        return convertToDTO(savedSlot);
    }

    @Transactional
    public MachineSlotDTO updateSlot(Long machineId, String slotCode, MachineSlotRequest request) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));

        MachineSlot slot = machineSlotRepository.findByMachineAndSlotCode(machine, slotCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy slot với mã: " + slotCode));

        // Kiểm tra mã slot trùng lặp (nếu thay đổi)
        if (!slot.getSlotCode().equals(request.getSlotCode()) &&
            machineSlotRepository.existsByMachineAndSlotCode(machine, request.getSlotCode())) {
            throw new RuntimeException("Slot với mã " + request.getSlotCode() + " đã tồn tại trong máy này");
        }

        slot.setSlotCode(request.getSlotCode());
        slot.setRowPosition(request.getRowPosition());
        slot.setColumnPosition(request.getColumnPosition());
        slot.setCapacity(request.getCapacity());
        slot.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);

        if (request.getProductId() != null) {
            Product product = productRepository.findById(request.getProductId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + request.getProductId()));
            slot.setProduct(product);
        } else {
            slot.setProduct(null);
        }

        MachineSlot updatedSlot = machineSlotRepository.save(slot);
        return convertToDTO(updatedSlot);
    }

    @Transactional
    public void deleteSlot(Long machineId, String slotCode) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));

        MachineSlot slot = machineSlotRepository.findByMachineAndSlotCode(machine, slotCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy slot với mã: " + slotCode));

        machineSlotRepository.delete(slot);
    }

    @Transactional
    public MachineSlotDTO assignProductToSlot(Long machineId, String slotCode, Long productId) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));

        MachineSlot slot = machineSlotRepository.findByMachineAndSlotCode(machine, slotCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy slot với mã: " + slotCode));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + productId));

        slot.setProduct(product);
        MachineSlot updatedSlot = machineSlotRepository.save(slot);
        return convertToDTO(updatedSlot);
    }

    @Transactional
    public MachineSlotDTO removeProductFromSlot(Long machineId, String slotCode) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy máy với ID: " + machineId));

        MachineSlot slot = machineSlotRepository.findByMachineAndSlotCode(machine, slotCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy slot với mã: " + slotCode));

        slot.setProduct(null);
        MachineSlot updatedSlot = machineSlotRepository.save(slot);
        return convertToDTO(updatedSlot);
    }

    private MachineSlotDTO convertToDTO(MachineSlot slot) {
        MachineSlotDTO dto = new MachineSlotDTO();
        dto.setId(slot.getId());
        dto.setMachine(machineService.getMachineById(slot.getMachine().getId()));
        dto.setSlotCode(slot.getSlotCode());
        dto.setRowPosition(slot.getRowPosition());
        dto.setColumnPosition(slot.getColumnPosition());
        dto.setCapacity(slot.getCapacity());
        dto.setIsActive(slot.getIsActive());
        dto.setCreatedAt(slot.getCreatedAt());
        dto.setUpdatedAt(slot.getUpdatedAt());

        if (slot.getProduct() != null) {
            ProductDTO productDTO = new ProductDTO();
            productDTO.setId(slot.getProduct().getId());
            productDTO.setName(slot.getProduct().getName());
            productDTO.setCategory(slot.getProduct().getCategory());
            productDTO.setImageUrl(slot.getProduct().getImageUrl());
            productDTO.setBasePrice(slot.getProduct().getBasePrice());
            productDTO.setStatus(slot.getProduct().getStatus());
            dto.setProduct(productDTO);
        }

        return dto;
    }
}


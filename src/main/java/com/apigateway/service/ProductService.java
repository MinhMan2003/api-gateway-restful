package com.apigateway.service;

import com.apigateway.dto.PriceScheduleDTO;
import com.apigateway.dto.ProductDTO;
import com.apigateway.dto.ProductRequest;
import com.apigateway.model.PriceSchedule;
import com.apigateway.model.Product;
import com.apigateway.model.ProductCategory;
import com.apigateway.model.ProductStatus;
import com.apigateway.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));
        return convertToDTO(product);
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByCategory(ProductCategory category) {
        return productRepository.findByCategory(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByStatus(ProductStatus status) {
        return productRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> searchProducts(String keyword) {
        return productRepository.searchByName(keyword).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductDTO createProduct(ProductRequest request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setBasePrice(request.getBasePrice());
        product.setStatus(request.getStatus());

        // Add price schedules
        if (request.getPriceSchedules() != null) {
            for (PriceScheduleDTO scheduleDTO : request.getPriceSchedules()) {
                PriceSchedule schedule = convertToEntity(scheduleDTO);
                product.addPriceSchedule(schedule);
            }
        }

        Product savedProduct = productRepository.save(product);
        return convertToDTO(savedProduct);
    }

    @Transactional
    public ProductDTO updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setBasePrice(request.getBasePrice());
        product.setStatus(request.getStatus());

        // Clear existing price schedules
        product.getPriceSchedules().clear();

        // Add new price schedules
        if (request.getPriceSchedules() != null) {
            for (PriceScheduleDTO scheduleDTO : request.getPriceSchedules()) {
                PriceSchedule schedule = convertToEntity(scheduleDTO);
                product.addPriceSchedule(schedule);
            }
        }

        Product updatedProduct = productRepository.save(product);
        return convertToDTO(updatedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

        // Delete associated image file if exists
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            fileStorageService.deleteFile(product.getImageUrl());
        }

        productRepository.delete(product);
    }

    @Transactional
    public ProductDTO uploadProductImage(Long id, MultipartFile file) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

        // Delete old image if exists
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            fileStorageService.deleteFile(product.getImageUrl());
        }

        // Store new image
        String filename = fileStorageService.storeFile(file);
        product.setImageUrl(filename);

        Product updatedProduct = productRepository.save(product);
        return convertToDTO(updatedProduct);
    }

    @Transactional(readOnly = true)
    public Double getCurrentPrice(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + productId));

        LocalTime currentTime = LocalTime.now();

        // Check if current time falls within any price schedule
        for (PriceSchedule schedule : product.getPriceSchedules()) {
            if (isTimeInRange(currentTime, schedule.getStartTime(), schedule.getEndTime())) {
                return schedule.getPrice();
            }
        }

        // Return base price if no schedule matches
        return product.getBasePrice();
    }

    private boolean isTimeInRange(LocalTime time, LocalTime start, LocalTime end) {
        if (start.isBefore(end)) {
            // Normal case: start < end (e.g., 09:00 - 17:00)
            return !time.isBefore(start) && !time.isAfter(end);
        } else {
            // Overnight case: start > end (e.g., 22:00 - 06:00)
            return !time.isBefore(start) || !time.isAfter(end);
        }
    }

    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setCategory(product.getCategory());
        dto.setImageUrl(product.getImageUrl());
        dto.setBasePrice(product.getBasePrice());
        dto.setStatus(product.getStatus());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());

        if (product.getPriceSchedules() != null) {
            dto.setPriceSchedules(product.getPriceSchedules().stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    private PriceScheduleDTO convertToDTO(PriceSchedule schedule) {
        PriceScheduleDTO dto = new PriceScheduleDTO();
        dto.setId(schedule.getId());
        dto.setStartTime(schedule.getStartTime());
        dto.setEndTime(schedule.getEndTime());
        dto.setPrice(schedule.getPrice());
        dto.setDescription(schedule.getDescription());
        return dto;
    }

    private PriceSchedule convertToEntity(PriceScheduleDTO dto) {
        PriceSchedule schedule = new PriceSchedule();
        schedule.setStartTime(dto.getStartTime());
        schedule.setEndTime(dto.getEndTime());
        schedule.setPrice(dto.getPrice());
        schedule.setDescription(dto.getDescription());
        return schedule;
    }
}



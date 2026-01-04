package com.apigateway.controller;

import com.apigateway.dto.ProductDTO;
import com.apigateway.dto.ProductRequest;
import com.apigateway.model.ProductCategory;
import com.apigateway.model.ProductStatus;
import com.apigateway.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        List<ProductDTO> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        ProductDTO product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable ProductCategory category) {
        List<ProductDTO> products = productService.getProductsByCategory(category);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ProductDTO>> getProductsByStatus(@PathVariable ProductStatus status) {
        List<ProductDTO> products = productService.getProductsByStatus(status);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> searchProducts(@RequestParam String keyword) {
        List<ProductDTO> products = productService.searchProducts(keyword);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}/current-price")
    public ResponseEntity<Map<String, Object>> getCurrentPrice(@PathVariable Long id) {
        Double currentPrice = productService.getCurrentPrice(id);
        Map<String, Object> response = new HashMap<>();
        response.put("productId", id);
        response.put("currentPrice", currentPrice);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductRequest request) {
        ProductDTO product = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        ProductDTO product = productService.updateProduct(id, request);
        return ResponseEntity.ok(product);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Xóa sản phẩm thành công");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/upload-image")
    public ResponseEntity<ProductDTO> uploadProductImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        ProductDTO product = productService.uploadProductImage(id, file);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/categories")
    public ResponseEntity<Map<String, String>> getCategories() {
        Map<String, String> categories = new HashMap<>();
        for (ProductCategory category : ProductCategory.values()) {
            categories.put(category.name(), category.getDisplayName());
        }
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/statuses")
    public ResponseEntity<Map<String, String>> getStatuses() {
        Map<String, String> statuses = new HashMap<>();
        for (ProductStatus status : ProductStatus.values()) {
            statuses.put(status.name(), status.getDisplayName());
        }
        return ResponseEntity.ok(statuses);
    }
}



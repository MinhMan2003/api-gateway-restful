package com.apigateway.repository;

import com.apigateway.model.Product;
import com.apigateway.model.ProductCategory;
import com.apigateway.model.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategory(ProductCategory category);
    
    List<Product> findByStatus(ProductStatus status);
    
    List<Product> findByCategoryAndStatus(ProductCategory category, ProductStatus status);
    
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:keyword%")
    List<Product> searchByName(@Param("keyword") String keyword);
    
    Optional<Product> findByName(String name);
}



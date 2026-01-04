package com.apigateway.repository;

import com.apigateway.model.InventoryHistory;
import com.apigateway.model.InventoryHistoryType;
import com.apigateway.model.Machine;
import com.apigateway.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InventoryHistoryRepository extends JpaRepository<InventoryHistory, Long> {
    List<InventoryHistory> findByMachine(Machine machine);
    
    List<InventoryHistory> findByProduct(Product product);
    
    List<InventoryHistory> findByMachineAndProduct(Machine machine, Product product);
    
    List<InventoryHistory> findByType(InventoryHistoryType type);
    
    @Query("SELECT h FROM InventoryHistory h WHERE h.machine = :machine ORDER BY h.createdAt DESC")
    List<InventoryHistory> findByMachineOrderByCreatedAtDesc(@Param("machine") Machine machine);
    
    @Query("SELECT h FROM InventoryHistory h WHERE h.createdAt BETWEEN :startDate AND :endDate ORDER BY h.createdAt DESC")
    List<InventoryHistory> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT h FROM InventoryHistory h WHERE h.machine = :machine AND h.createdAt BETWEEN :startDate AND :endDate ORDER BY h.createdAt DESC")
    List<InventoryHistory> findByMachineAndDateRange(@Param("machine") Machine machine,
                                                      @Param("startDate") LocalDateTime startDate,
                                                      @Param("endDate") LocalDateTime endDate);
}



package com.apigateway.repository;

import com.apigateway.model.Inventory;
import com.apigateway.model.Machine;
import com.apigateway.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByMachineAndProduct(Machine machine, Product product);
    
    List<Inventory> findByMachine(Machine machine);
    
    List<Inventory> findByProduct(Product product);
    
    @Query("SELECT i FROM Inventory i WHERE i.quantity <= i.threshold")
    List<Inventory> findLowStockItems();
    
    @Query("SELECT i FROM Inventory i WHERE i.machine = :machine AND i.quantity <= i.threshold")
    List<Inventory> findLowStockItemsByMachine(@Param("machine") Machine machine);
    
    @Query("SELECT i FROM Inventory i WHERE i.machine = :machine")
    List<Inventory> findAllByMachine(@Param("machine") Machine machine);
}



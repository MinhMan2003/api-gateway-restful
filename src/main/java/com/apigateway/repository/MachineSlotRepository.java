package com.apigateway.repository;

import com.apigateway.model.Machine;
import com.apigateway.model.MachineSlot;
import com.apigateway.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MachineSlotRepository extends JpaRepository<MachineSlot, Long> {
    List<MachineSlot> findByMachine(Machine machine);
    
    Optional<MachineSlot> findByMachineAndSlotCode(Machine machine, String slotCode);
    
    List<MachineSlot> findByMachineAndIsActive(Machine machine, Boolean isActive);
    
    List<MachineSlot> findByProduct(Product product);
    
    @Query("SELECT s FROM MachineSlot s WHERE s.machine = :machine ORDER BY s.rowPosition, s.columnPosition")
    List<MachineSlot> findByMachineOrderByPosition(@Param("machine") Machine machine);
    
    boolean existsByMachineAndSlotCode(Machine machine, String slotCode);
}



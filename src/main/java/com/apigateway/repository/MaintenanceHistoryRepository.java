package com.apigateway.repository;

import com.apigateway.model.Machine;
import com.apigateway.model.MaintenanceHistory;
import com.apigateway.model.MaintenanceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MaintenanceHistoryRepository extends JpaRepository<MaintenanceHistory, Long> {
    List<MaintenanceHistory> findByMachine(Machine machine);
    
    List<MaintenanceHistory> findByMaintenanceType(MaintenanceType type);
    
    @Query("SELECT m FROM MaintenanceHistory m WHERE m.machine = :machine ORDER BY m.maintenanceDate DESC")
    List<MaintenanceHistory> findByMachineOrderByMaintenanceDateDesc(@Param("machine") Machine machine);
    
    @Query("SELECT m FROM MaintenanceHistory m WHERE m.machine = :machine AND m.maintenanceDate BETWEEN :startDate AND :endDate ORDER BY m.maintenanceDate DESC")
    List<MaintenanceHistory> findByMachineAndDateRange(@Param("machine") Machine machine,
                                                       @Param("startDate") LocalDateTime startDate,
                                                       @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT m FROM MaintenanceHistory m WHERE m.nextMaintenanceDate <= :date AND m.nextMaintenanceDate IS NOT NULL")
    List<MaintenanceHistory> findUpcomingMaintenances(@Param("date") LocalDateTime date);
}



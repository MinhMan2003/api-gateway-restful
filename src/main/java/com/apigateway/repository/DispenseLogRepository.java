package com.apigateway.repository;

import com.apigateway.model.DispenseLog;
import com.apigateway.model.DispenseStatus;
import com.apigateway.model.Machine;
import com.apigateway.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DispenseLogRepository extends JpaRepository<DispenseLog, Long> {
    List<DispenseLog> findByOrder(Order order);
    
    List<DispenseLog> findByMachine(Machine machine);
    
    List<DispenseLog> findByStatus(DispenseStatus status);
    
    @Query("SELECT d FROM DispenseLog d WHERE d.createdAt BETWEEN :startDate AND :endDate ORDER BY d.createdAt DESC")
    List<DispenseLog> findByDateRange(@Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate);
}



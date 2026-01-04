package com.apigateway.repository;

import com.apigateway.model.LogLevel;
import com.apigateway.model.Machine;
import com.apigateway.model.Order;
import com.apigateway.model.SystemLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SystemLogRepository extends JpaRepository<SystemLog, Long> {
    List<SystemLog> findByLogLevel(LogLevel logLevel);
    
    List<SystemLog> findByCategory(String category);
    
    List<SystemLog> findByMachine(Machine machine);
    
    List<SystemLog> findByOrder(Order order);
    
    @Query("SELECT l FROM SystemLog l WHERE l.logLevel IN ('ERROR', 'FATAL') ORDER BY l.createdAt DESC")
    List<SystemLog> findErrorLogs();
    
    @Query("SELECT l FROM SystemLog l WHERE l.createdAt BETWEEN :startDate AND :endDate ORDER BY l.createdAt DESC")
    List<SystemLog> findByDateRange(@Param("startDate") LocalDateTime startDate,
                                    @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT l FROM SystemLog l WHERE l.logLevel IN ('ERROR', 'FATAL') AND l.createdAt BETWEEN :startDate AND :endDate ORDER BY l.createdAt DESC")
    List<SystemLog> findErrorLogsByDateRange(@Param("startDate") LocalDateTime startDate,
                                             @Param("endDate") LocalDateTime endDate);
}



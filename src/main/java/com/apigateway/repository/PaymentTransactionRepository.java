package com.apigateway.repository;

import com.apigateway.model.Order;
import com.apigateway.model.PaymentTransaction;
import com.apigateway.model.PaymentTransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    Optional<PaymentTransaction> findByPayosCode(String payosCode);
    
    Optional<PaymentTransaction> findByOrder(Order order);
    
    List<PaymentTransaction> findByStatus(PaymentTransactionStatus status);
    
    @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.status = 'PENDING' AND pt.expiredAt <= :now")
    List<PaymentTransaction> findExpiredTransactions(@Param("now") LocalDateTime now);
    
    @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.createdAt BETWEEN :startDate AND :endDate ORDER BY pt.createdAt DESC")
    List<PaymentTransaction> findByDateRange(@Param("startDate") LocalDateTime startDate,
                                             @Param("endDate") LocalDateTime endDate);
}



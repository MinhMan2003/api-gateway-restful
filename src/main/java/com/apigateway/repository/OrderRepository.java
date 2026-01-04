package com.apigateway.repository;

import com.apigateway.model.Machine;
import com.apigateway.model.Order;
import com.apigateway.model.OrderStatus;
import com.apigateway.model.PaymentStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product", "machine"})
    Optional<Order> findByOrderCode(String orderCode);
    
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product", "machine"})
    List<Order> findByOrderStatus(OrderStatus orderStatus);
    
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product", "machine"})
    List<Order> findByPaymentStatus(PaymentStatus paymentStatus);
    
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product", "machine"})
    List<Order> findByMachine(Machine machine);
    
    List<Order> findByMachineAndOrderStatus(Machine machine, OrderStatus orderStatus);
    
    List<Order> findByMachineAndPaymentStatus(Machine machine, PaymentStatus paymentStatus);
    
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product", "machine"})
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt DESC")
    List<Order> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                @Param("endDate") LocalDateTime endDate);
    
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product", "machine"})
    @Query("SELECT o FROM Order o WHERE o.machine = :machine AND o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt DESC")
    List<Order> findByMachineAndDateRange(@Param("machine") Machine machine,
                                           @Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate);
    
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product", "machine"})
    @Query("SELECT o FROM Order o WHERE o.orderStatus = :orderStatus AND o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt DESC")
    List<Order> findByOrderStatusAndDateRange(@Param("orderStatus") OrderStatus orderStatus,
                                             @Param("startDate") LocalDateTime startDate,
                                             @Param("endDate") LocalDateTime endDate);
    
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product", "machine"})
    @Query("SELECT o FROM Order o WHERE o.paymentStatus = :paymentStatus AND o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt DESC")
    List<Order> findByPaymentStatusAndDateRange(@Param("paymentStatus") PaymentStatus paymentStatus,
                                               @Param("startDate") LocalDateTime startDate,
                                               @Param("endDate") LocalDateTime endDate);
    
    @Override
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product", "machine"})
    List<Order> findAll();
    
    @Override
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product", "machine"})
    Optional<Order> findById(Long id);
}

package com.apigateway.repository;

import com.apigateway.model.Machine;
import com.apigateway.model.Notification;
import com.apigateway.model.NotificationType;
import com.apigateway.model.AlertSeverity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByType(NotificationType type);
    
    List<Notification> findBySeverity(AlertSeverity severity);
    
    List<Notification> findByIsRead(Boolean isRead);
    
    List<Notification> findByIsResolved(Boolean isResolved);
    
    List<Notification> findByMachine(Machine machine);
    
    @Query("SELECT n FROM Notification n WHERE n.isRead = false ORDER BY n.createdAt DESC")
    List<Notification> findUnreadNotifications();
    
    @Query("SELECT n FROM Notification n WHERE n.isResolved = false ORDER BY n.createdAt DESC")
    List<Notification> findUnresolvedNotifications();
    
    @Query("SELECT n FROM Notification n WHERE n.createdAt BETWEEN :startDate AND :endDate ORDER BY n.createdAt DESC")
    List<Notification> findByDateRange(@Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.isRead = false")
    Long countUnreadNotifications();
}



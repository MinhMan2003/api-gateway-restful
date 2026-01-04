package com.apigateway.repository;

import com.apigateway.model.Machine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MachineRepository extends JpaRepository<Machine, Long> {
    Optional<Machine> findByCode(String code);
    
    List<Machine> findByStatus(Boolean status);
    
    boolean existsByCode(String code);
}



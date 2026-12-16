package com.smartbanking.fraud.repository;

import com.smartbanking.fraud.entity.SecurityAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SecurityAlertRepository extends JpaRepository<SecurityAlert, Long> {
    List<SecurityAlert> findAllByOrderByCreatedAtDesc();
    long countByResolvedFalse();
}

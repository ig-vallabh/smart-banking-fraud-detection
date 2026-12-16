package com.smartbanking.fraud.repository;

import com.smartbanking.fraud.entity.IotSensorLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface IotSensorLogRepository extends JpaRepository<IotSensorLog, Long> {
    List<IotSensorLog> findTop20ByOrderByRecordedAtDesc();
    Optional<IotSensorLog> findTop1ByOrderByRecordedAtDesc();
}

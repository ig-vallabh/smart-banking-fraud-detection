package com.smartbanking.fraud.service;

import com.smartbanking.fraud.entity.*;
import com.smartbanking.fraud.repository.BankTransactionRepository;
import com.smartbanking.fraud.repository.IotSensorLogRepository;
import com.smartbanking.fraud.repository.SecurityAlertRepository;
import com.smartbanking.fraud.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Seeds local synthetic demo users and baseline telemetry when the database is empty.
 * Skipped during automated test profile execution.
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BankTransactionRepository transactionRepository;
    private final IotSensorLogRepository iotRepository;
    private final SecurityAlertRepository alertRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           BankTransactionRepository transactionRepository,
                           IotSensorLogRepository iotRepository,
                           SecurityAlertRepository alertRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.iotRepository = iotRepository;
        this.alertRepository = alertRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@smartbanking.local");
            admin.setFullName("Security Admin");
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
            admin.setRole(Role.ROLE_ADMIN);
            userRepository.save(admin);
        }

        if (!userRepository.existsByUsername("analyst")) {
            User analyst = new User();
            analyst.setUsername("analyst");
            analyst.setEmail("analyst@smartbanking.local");
            analyst.setFullName("Risk Analyst");
            analyst.setPasswordHash(passwordEncoder.encode("User@123"));
            analyst.setRole(Role.ROLE_USER);
            userRepository.save(analyst);
        }

        if (transactionRepository.count() == 0) {
            BankTransaction tx1 = new BankTransaction();
            tx1.setTransactionCode("TXN-SEED-1001");
            tx1.setCustomerId("CUST-SYN-101");
            tx1.setAmount(BigDecimal.valueOf(3250.00));
            tx1.setLocation("Bengaluru, IN");
            tx1.setMerchantCategory("GROCERY");
            tx1.setDeviceType("MOBILE_APP");
            tx1.setTransactionHour(14);
            tx1.setInternational(false);
            tx1.setFailedAttempts24h(0);
            tx1.setDistanceFromHomeKm(4.2);
            tx1.setStatus(TransactionStatus.LEGITIMATE);
            tx1.setFraudProbability(0.03);
            tx1.setRiskScore(3);
            tx1.setPredictionLabel("LEGITIMATE");
            tx1.setTransactionTimestamp(Instant.now().minusSeconds(3600));
            transactionRepository.save(tx1);

            BankTransaction tx2 = new BankTransaction();
            tx2.setTransactionCode("TXN-SEED-1002");
            tx2.setCustomerId("CUST-SYN-204");
            tx2.setAmount(BigDecimal.valueOf(148000.00));
            tx2.setLocation("Moscow, RU");
            tx2.setMerchantCategory("WIRE_TRANSFER");
            tx2.setDeviceType("WEB_BROWSER");
            tx2.setTransactionHour(2);
            tx2.setInternational(true);
            tx2.setFailedAttempts24h(4);
            tx2.setDistanceFromHomeKm(4920.0);
            tx2.setStatus(TransactionStatus.SUSPICIOUS);
            tx2.setFraudProbability(0.89);
            tx2.setRiskScore(89);
            tx2.setPredictionLabel("SUSPICIOUS");
            tx2.setTransactionTimestamp(Instant.now().minusSeconds(1800));
            transactionRepository.save(tx2);

            SecurityAlert alert = new SecurityAlert();
            alert.setAlertType(AlertType.FRAUD_TRANSACTION);
            alert.setSeverity(AlertSeverity.HIGH);
            alert.setTitle("Suspicious Transaction Flagged: TXN-SEED-1002");
            alert.setDescription("Synthetic seed alert: High-value international wire transfer with 4 failed attempts.");
            alert.setReferenceId("TXN-SEED-1002");
            alertRepository.save(alert);
        }

        if (iotRepository.count() == 0) {
            IotSensorLog log = new IotSensorLog();
            log.setAtmId("ATM-BLR-01");
            log.setLocation("MG Road Branch, Bengaluru");
            log.setMotionDetected(false);
            log.setDoorOpen(false);
            log.setVibrationLevel(0.15);
            log.setTemperatureC(24.5);
            log.setSecurityStatus(SecurityStatus.NORMAL);
            log.setAlertMessage("Baseline ATM security check passed.");
            log.setSourceMode("SIMULATED");
            iotRepository.save(log);
        }
    }
}

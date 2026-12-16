-- ============================================================
-- Optional Sample Seed Data (Synthetic Data Only)
-- Note: Default demo login users are automatically seeded by
-- Spring Boot DataInitializer with BCrypt password hashing.
-- ============================================================

USE smart_banking_db;

INSERT IGNORE INTO transactions (
    transaction_code, customer_id, amount, currency, location, merchant_category,
    device_type, transaction_hour, is_international, failed_attempts_24h,
    distance_from_home_km, status, fraud_probability, risk_score, prediction_label,
    model_version, payload_hash, blockchain_tx_hash, blockchain_verified
) VALUES
(
    'TXN-DEMO-1001', 'CUST-SYN-001', 2450.00, 'INR', 'Bengaluru, IN', 'GROCERY',
    'MOBILE_APP', 14, FALSE, 0, 3.5, 'LEGITIMATE', 0.04, 4, 'LEGITIMATE',
    'rf-v1', NULL, NULL, FALSE
),
(
    'TXN-DEMO-1002', 'CUST-SYN-002', 185000.00, 'INR', 'Moscow, RU', 'ELECTRONICS',
    'WEB_BROWSER', 2, TRUE, 4, 4850.0, 'SUSPICIOUS', 0.91, 91, 'SUSPICIOUS',
    'rf-v1', NULL, NULL, FALSE
);

INSERT INTO iot_sensor_logs (
    atm_id, location, motion_detected, door_open, vibration_level, temperature_c,
    security_status, alert_message, source_mode
) VALUES
(
    'ATM-BLR-01', 'MG Road Branch, Bengaluru', FALSE, FALSE, 0.12, 24.8,
    'NORMAL', 'Routine heartbeat: ATM enclosure secure.', 'SIMULATED'
);

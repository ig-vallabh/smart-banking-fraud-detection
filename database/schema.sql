-- ============================================================
-- Smart Banking & Financial Fraud Detection System
-- MySQL Database Schema (Compatible with MySQL 8.x / 9.x)
-- ============================================================

CREATE DATABASE IF NOT EXISTS smart_banking_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE smart_banking_db;

-- 1. Users table (Authentication & Role-Based Access Control)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ROLE_USER',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Banking Transactions table (Synthetic customer IDs only - no real PII)
CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_code VARCHAR(64) NOT NULL UNIQUE,
    customer_id VARCHAR(40) NOT NULL,
    amount DECIMAL(14, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    location VARCHAR(100) NOT NULL,
    merchant_category VARCHAR(60) NOT NULL,
    device_type VARCHAR(40) NOT NULL,
    transaction_hour INT NOT NULL,
    is_international BOOLEAN NOT NULL DEFAULT FALSE,
    failed_attempts_24h INT NOT NULL DEFAULT 0,
    distance_from_home_km DOUBLE NOT NULL DEFAULT 0.0,
    transaction_timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'LEGITIMATE',
    fraud_probability DOUBLE NOT NULL DEFAULT 0.0,
    risk_score INT NOT NULL DEFAULT 0,
    prediction_label VARCHAR(30) NOT NULL DEFAULT 'LEGITIMATE',
    model_version VARCHAR(40) DEFAULT 'rf-v1',
    payload_hash VARCHAR(66),
    blockchain_tx_hash VARCHAR(80),
    blockchain_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_by_user_id BIGINT NULL,
    CONSTRAINT fk_txn_user FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_txn_status ON transactions(status);
CREATE INDEX idx_txn_timestamp ON transactions(transaction_timestamp);
CREATE INDEX idx_txn_customer ON transactions(customer_id);

-- 3. IoT ATM Security Sensor Logs
CREATE TABLE IF NOT EXISTS iot_sensor_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    atm_id VARCHAR(40) NOT NULL,
    location VARCHAR(120) NOT NULL,
    motion_detected BOOLEAN NOT NULL DEFAULT FALSE,
    door_open BOOLEAN NOT NULL DEFAULT FALSE,
    vibration_level DOUBLE NOT NULL DEFAULT 0.0,
    temperature_c DOUBLE NOT NULL DEFAULT 25.0,
    security_status VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    alert_message VARCHAR(255),
    source_mode VARCHAR(30) NOT NULL DEFAULT 'SIMULATED',
    recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_iot_atm ON iot_sensor_logs(atm_id);
CREATE INDEX idx_iot_recorded_at ON iot_sensor_logs(recorded_at);

-- 4. Security Alerts (Suspicious transactions, ATM tampering, Blockchain mismatch)
CREATE TABLE IF NOT EXISTS security_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    alert_type VARCHAR(40) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(500) NOT NULL,
    reference_id VARCHAR(80),
    resolved BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_alert_severity ON security_alerts(severity);
CREATE INDEX idx_alert_resolved ON security_alerts(resolved);

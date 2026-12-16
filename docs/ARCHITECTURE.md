# System Architecture

## High-Level Architecture

```mermaid
flowchart LR
    FE["Frontend Dashboard<br/>(HTML, Bootstrap, Chart.js)"] -->|REST + JWT| BE["Java 17 Spring Boot API<br/>(Port 8080)"]
    IOT["ESP32 ATM Sensors / Simulator<br/>(PIR + Door Sensor)"] -->|POST /api/iot/readings<br/>X-IoT-API-Key| BE
    BE -->|POST /predict| AI["Python AI Service<br/>(Scikit-learn + Starlette, Port 5000)"]
    BE -->|JPA / JDBC| DB[("MySQL Database<br/>smart_banking_db")]
    BE -->|Web3j JSON-RPC| BC["Hardhat Local Ethereum<br/>(TransactionRegistry.sol, Port 8545)"]
```

## Module Responsibilities

1. **Frontend (`frontend/`)**: Responsive Bootstrap 5 admin dashboard and login/registration pages communicating with Spring Boot via JWT Bearer tokens.
2. **Java Backend (`backend/`)**: Orchestrates authentication (BCrypt + JWT), transaction persistence, calls the Python AI service, evaluates IoT ATM security rules, generates `LOW`/`MEDIUM`/`HIGH` alerts, and interacts with Ethereum via Web3j.
3. **Python AI Service (`ai-service/`)**: Trains an imbalance-aware `RandomForestClassifier` pipeline on synthetic transactions and serves `fraud_probability` + `risk_score` predictions over HTTP.
4. **IoT ATM Security (`iot/`)**: ESP32 Arduino sketch reading HC-SR501 PIR motion and MC-38 magnetic door sensors, plus a Python simulator for hardware-free demos.
5. **Blockchain (`blockchain/`)**: Solidity `TransactionRegistry` smart contract deployed to Hardhat localhost (`chainId 31337`). Stores **only SHA-256 hashes of non-sensitive metadata** so database tampering is immediately detectable.
6. **Database (`database/`)**: MySQL relational schema for `users`, `transactions`, `iot_sensor_logs`, and `security_alerts`.

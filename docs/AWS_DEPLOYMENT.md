# AWS Cloud Deployment Guide

This guide explains how to deploy the Smart Banking & Financial Fraud Detection platform to **AWS (EC2 + RDS MySQL)** securely without exposing passwords, private keys, or API keys.

---

## 1. Recommended AWS Architecture

| Component | AWS Service | Notes |
| :--- | :--- | :--- |
| **Database** | **Amazon RDS for MySQL** | Managed MySQL 8.x instance in a private subnet |
| **Java Backend + Python AI + Frontend** | **Amazon EC2** (`t3.small` or `t3.medium`, Ubuntu 22.04/24.04) | Runs Spring Boot (`8080`), Python AI (`5000`), and Nginx (`80`/`443`) |
| **Blockchain (Demo)** | Hardhat local node (or Sepolia Testnet via Infura/Alchemy) | Keep private keys strictly in server environment variables |
| **Reverse Proxy & TLS** | Nginx + Let's Encrypt (`certbot`) | Serves `frontend/` and proxies `/api/` to `localhost:8080` |

---

## 2. Security Groups (Firewall Rules)

1. **EC2 Security Group (`smart-banking-ec2-sg`)**:
   - Inbound `80` (HTTP) & `443` (HTTPS): `0.0.0.0/0` (public dashboard access)
   - Inbound `22` (SSH): **Your IP only** (`My IP`)
   - Do **NOT** expose port `5000` (AI service) or `8545` (Hardhat) publicly; Spring Boot accesses them over `127.0.0.1`.
2. **RDS Security Group (`smart-banking-rds-sg`)**:
   - Inbound `3306` (MySQL): **Only** from `smart-banking-ec2-sg`.

---

## 3. Environment Variable Setup on EC2

Never hardcode secrets in `application.properties` or commit `.env` to GitHub. On your EC2 instance, create `/etc/smart-banking.env` with restricted permissions (`chmod 600 /etc/smart-banking.env`):

```bash
DB_HOST=your-rds-endpoint.region.rds.amazonaws.com
DB_PORT=3306
DB_NAME=smart_banking_db
DB_USER=admin
DB_PASSWORD=<strong-rds-password>

JWT_SECRET=<generate-with-openssl-rand-hex-32>
SERVER_PORT=8080

AI_SERVICE_URL=http://127.0.0.1:5000
IOT_API_KEY=<generate-strong-iot-device-key>

BLOCKCHAIN_RPC_URL=http://127.0.0.1:8545
BLOCKCHAIN_CONTRACT_ADDRESS=<deployed-contract-address>
BLOCKCHAIN_PRIVATE_KEY=<testnet-or-local-signer-key-never-mainnet>
```

---

## 4. Running Services on EC2

1. **Install runtime dependencies on Ubuntu EC2:**
   ```bash
   sudo apt update && sudo apt install -y openjdk-17-jdk python3-venv python3-pip nginx
   ```
2. **Start Python AI Service:**
   ```bash
   cd ~/smart-banking-fraud-detection/ai-service
   python3 -m venv venv && source venv/bin/activate
   pip install -r requirements.txt
   python src/train_model.py
   nohup python src/app.py > ai.log 2>&1 &
   ```
3. **Build & Run Spring Boot JAR:**
   ```bash
   cd ~/smart-banking-fraud-detection/backend
   ./mvnw clean package -DskipTests   # or: mvn clean package -DskipTests
   set -a && source /etc/smart-banking.env && set +a
   nohup java -jar target/fraud-detection-backend-1.0.0.jar > backend.log 2>&1 &
   ```
4. **Configure Nginx** to serve `frontend/` static files and proxy `/api/` to `http://127.0.0.1:8080/api/`.
5. **Update `frontend/js/config.js`** (or `localStorage.setItem("API_BASE_URL", "/api")`) so browser requests go through Nginx over HTTPS.

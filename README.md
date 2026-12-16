# AI-Powered Smart Banking and Financial Fraud Detection System

**Academic Project (B.Tech CSE — AI & Data Science)**  
An integrated security prototype combining **Machine Learning (Python + Scikit-learn)**, **IoT ATM Monitoring (ESP32 + Simulator)**, **Blockchain Tamper-Evident Logging (Solidity + Hardhat + Web3j)**, **Java Spring Boot REST APIs**, **MySQL**, and a **Bootstrap + Chart.js Admin Dashboard**, ready for **AWS Deployment**.

> **Important Academic Disclaimer:**  
> - All banking transactions, customer identifiers (`CUST-SYN-*`), and credentials in this project are **100% synthetic**. Never connect this prototype to real banking accounts or real customer PII.  
> - Machine learning fraud predictions provide **probabilistic risk scores** and **do not guarantee** fraud detection.  
> - Only SHA-256 hashes of non-sensitive transaction metadata are stored on the blockchain—never customer credentials or sensitive PII.

---

## Project Folder Structure

```text
smart-banking-fraud-detection/
├── ai-service/          # Python dataset generator, Scikit-learn trainer & ASGI prediction API
├── backend/             # Java 17 Spring Boot REST APIs, Spring Security (JWT), JPA & Web3j
├── blockchain/          # Hardhat local Ethereum node, TransactionRegistry.sol & deploy/test scripts
├── database/            # MySQL schema (schema.sql) and optional sample seed SQL
├── docs/                # Architecture diagram, AWS deployment guide, testing report & screenshots/
├── frontend/            # Responsive HTML/CSS/JS + Bootstrap 5 + Chart.js dashboard & auth pages
├── iot/                 # ESP32 Arduino sketch (PIR + Magnetic Door) & Python IoT simulator
├── tests/               # Python AI unit tests & full-stack end-to-end verification script
├── .env.example         # Environment variable template (safe to commit)
├── .gitignore           # Excludes .env, secrets, node_modules, target, venv, __pycache__
└── PROJECT_CHECKLIST.md # Phase-by-phase progress tracker
```

---

## Prerequisites (Windows 10/11)

1. **Java 17 LTS** (`java -version`, `javac -version`)
2. **Apache Maven 3.9+** (`mvn -version`)
3. **Python 3.11+ / 3.15** (`python --version`, `pip --version`)
4. **MySQL Server 8.x / 9.x** (`mysql --version`, service running on port `3306`)
5. **Node.js 20/22 LTS & npm** (`node -v`, `npm -v`)
6. **Git for Windows** (`git --version`)

---

## Quick Start (Local Development)

### Step 1: Configure Environment Variables
Copy `.env.example` to `.env` (never commit `.env` to GitHub) and enter your local MySQL password:
```powershell
Copy-Item .env.example .env
```

### Step 2: Initialize MySQL Database
Log in to MySQL and create the schema (Spring Boot also auto-creates `smart_banking_db` on startup if `DB_USER`/`DB_PASSWORD` are set):
```powershell
mysql -u root -p < database\schema.sql
```

### Step 3: Train & Start the Python AI Fraud Service (Terminal 1)
```powershell
cd ai-service
pip install -r requirements.txt
python src\generate_dataset.py
python src\train_model.py
python src\app.py
```
AI service runs on `http://localhost:5000` (`/health`, `/metrics`, `/predict`).

### Step 4: Start Hardhat Local Blockchain & Deploy Smart Contract (Terminal 2 & 3)
In **Terminal 2** (keep running):
```powershell
cd blockchain
npm install
npx hardhat node
```
Copy **Account #0's private key** printed by `hardhat node`, then in **Terminal 3**:
```powershell
cd blockchain
npx hardhat run scripts/deploy.js --network localhost
```
Copy the printed `TransactionRegistry` contract address.

### Step 5: Start Java Spring Boot Backend (Terminal 3)
Set environment variables in PowerShell and launch Spring Boot:
```powershell
cd backend
$env:DB_PASSWORD="your_mysql_password"
$env:BLOCKCHAIN_CONTRACT_ADDRESS="<paste-deployed-contract-address>"
$env:BLOCKCHAIN_PRIVATE_KEY="<paste-hardhat-account-0-private-key>"
mvn spring-boot:run
```
Backend runs on `http://localhost:8080`.  
Default synthetic demo accounts (seeded automatically):
- **Admin:** `admin` / `Admin@123`
- **Analyst:** `analyst` / `User@123`

### Step 6: Open Frontend Dashboard
Open `frontend/login.html` with **VS Code Live Server** (right-click `frontend/login.html` → **Open with Live Server**) and sign in!

### Step 7: Run IoT Simulator (Optional Hardware-Free Mode)
```powershell
python iot\simulator\atm_iot_simulator.py --scenario stream --count 5
```

---

## Pushing This Project to GitHub (`https://github.com/ig-vallabh`)

1. **Create a new empty repository** on https://github.com/ig-vallabh (for example, `smart-banking-fraud-detection`) **without** initializing a README or `.gitignore` on GitHub.
2. **Initialize Git and verify no secrets are tracked** (`.env` is already ignored by `.gitignore`):
   ```powershell
   cd "c:\Users\kuchi\OneDrive\Desktop\sem project\smart-banking-fraud-detection"
   git init
   git status
   ```
3. **Commit all project files:**
   ```powershell
   git add .
   git commit -m "Initial commit: AI-powered smart banking fraud detection system"
   ```
4. **Connect to your GitHub repository and push:**
   ```powershell
   git branch -M main
   git remote add origin https://github.com/ig-vallabh/smart-banking-fraud-detection.git
   git push -u origin main
   ```
5. **Future updates:**
   ```powershell
   git add .
   git commit -m "Describe your update"
   git push
   ```

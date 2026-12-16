# Testing & Verification Guide

> **Note:** In accordance with project verification rules, a test is only marked **PASSED** after it has actually been executed and its output observed on your machine.

## Test Suites Included

| Module | Test File / Command | What It Verifies |
| :--- | :--- | :--- |
| **Python AI Service** | `python ai-service/src/train_model.py`<br>`python -m unittest tests/test_ai_service.py -v` | Data cleaning, imbalanced model training, precision/recall/F1/confusion matrix, `/predict` API scoring |
| **Java Backend (JUnit + H2)** | `cd backend && mvn test` | Spring Boot context, user registration/login, JWT auth, transaction creation, IoT reading & HIGH alert, dashboard summary |
| **Blockchain (Hardhat)** | `cd blockchain && npm install && npx hardhat test` | Solidity compilation, recording transaction SHA-256 hash, integrity verification, tamper detection, duplicate guard |
| **IoT Simulator** | `python iot/simulator/atm_iot_simulator.py --scenario intrusion` | Simulated PIR motion + door open telemetry delivery to Spring Boot |
| **End-to-End Integration** | `python tests/e2e_integration_test.py` | Full live flow across Python AI, Spring Boot, MySQL, IoT, and Blockchain |

## Execution Status Log

- **Environment Check (Observed):** `Python 3.15.2` (with `pandas 3.1.2`, `numpy 2.5.5`, `scikit-learn 1.9.1`, `starlette 1.10.0`, `uvicorn 0.55.0`), `MySQL Server 9.7.1` (not yet on `PATH`), and `VS Code 1.131.0` were verified present.
- **Pending Local Prerequisite Installs:** `Java 17 LTS`, `Maven`, `Node.js LTS`, `Git`, and adding MySQL to `PATH` must be completed on your Windows PC before running `mvn test`, `hardhat test`, and `git push`.
- **Workspace Sandbox Note:** Automated test execution inside `OneDrive\Desktop\sem project` was blocked by OS sandbox permissions when invoked externally; please run the commands above inside your local VS Code PowerShell terminal and record your observed outputs here for your final academic report.

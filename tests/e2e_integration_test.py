"""
End-to-End Integration Verification Script.
Requires:
  1. Python AI Service running on http://localhost:5000
  2. MySQL running locally
  3. (Optional) Hardhat node + deployed contract for blockchain verification
  4. Spring Boot Backend running on http://localhost:8080

Run:
    python tests/e2e_integration_test.py
"""
import os
import sys
import requests

BACKEND = os.environ.get("BACKEND_URL", "http://localhost:8080/api")
AI_URL = os.environ.get("AI_SERVICE_URL", "http://localhost:5000")
IOT_KEY = os.environ.get("IOT_API_KEY", "dev-iot-sensor-key-change-me")


def run_e2e():
    print("1. Checking Python AI service /health ...")
    ai_res = requests.get(f"{AI_URL}/health", timeout=5)
    assert ai_res.status_code == 200, f"AI health failed: {ai_res.text}"
    print("   PASS:", ai_res.json())

    print("2. Checking Spring Boot /api/health ...")
    be_res = requests.get(f"{BACKEND}/health", timeout=5)
    assert be_res.status_code == 200, f"Backend health failed: {be_res.text}"
    print("   PASS:", be_res.json())

    print("3. Authenticating admin user ...")
    login_res = requests.post(
        f"{BACKEND}/auth/login",
        json={"username": "admin", "password": os.environ.get("DEMO_ADMIN_PASS", "Admin@123")},
        timeout=5,
    )
    assert login_res.status_code == 200, f"Login failed: {login_res.text}"
    token = login_res.json()["token"]
    headers = {"Authorization": f"Bearer {token}"}
    print("   PASS: JWT acquired")

    print("4. Creating suspicious synthetic transaction (Backend -> AI -> MySQL -> Blockchain) ...")
    txn_res = requests.post(
        f"{BACKEND}/transactions",
        headers=headers,
        json={
            "customerId": "CUST-E2E-999",
            "amount": 195000,
            "currency": "INR",
            "location": "Moscow, RU",
            "merchantCategory": "WIRE_TRANSFER",
            "deviceType": "WEB_BROWSER",
            "transactionHour": 2,
            "international": True,
            "failedAttempts24h": 4,
            "distanceFromHomeKm": 5100,
        },
        timeout=10,
    )
    assert txn_res.status_code == 200, f"Transaction creation failed: {txn_res.text}"
    txn = txn_res.json()
    print("   PASS:", txn["transactionCode"], "Status:", txn["status"], "Risk:", txn["riskScore"])

    print("5. Sending simulated IoT ATM intrusion reading ...")
    iot_res = requests.post(
        f"{BACKEND}/iot/readings",
        headers={"X-IoT-API-Key": IOT_KEY},
        json={
            "atmId": "ATM-E2E-01",
            "location": "E2E Test Branch",
            "motionDetected": True,
            "doorOpen": True,
            "vibrationLevel": 4.4,
            "temperatureC": 28.0,
            "authorizedMaintenance": False,
            "sourceMode": "SIMULATED",
        },
        timeout=5,
    )
    assert iot_res.status_code == 200, f"IoT ingestion failed: {iot_res.text}"
    assert iot_res.json()["securityStatus"] == "ALERT"
    print("   PASS: IoT ALERT generated")

    print("6. Verifying transaction integrity via Blockchain endpoint ...")
    bc_res = requests.get(f"{BACKEND}/blockchain/verify/{txn['transactionCode']}", headers=headers, timeout=10)
    assert bc_res.status_code == 200, f"Blockchain verify failed: {bc_res.text}"
    print("   PASS:", bc_res.json()["message"])

    print("7. Checking Dashboard Summary ...")
    sum_res = requests.get(f"{BACKEND}/dashboard/summary", headers=headers, timeout=5)
    assert sum_res.status_code == 200
    summary = sum_res.json()
    print(f"   PASS: TotalTxns={summary['totalTransactions']}, Alerts={summary['unresolvedAlertsCount']}")


if __name__ == "__main__":
    try:
        run_e2e()
        print("\nALL E2E CHECKS COMPLETED SUCCESSFULLY.")
    except Exception as exc:
        print(f"\nE2E CHECK FAILED: {exc}")
        sys.exit(1)

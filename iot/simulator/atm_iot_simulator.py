"""
Simulated ESP32 ATM Security Telemetry Client.
Use this mode when physical ESP32, PIR, and magnetic door sensors are unavailable.
Sends realistic normal and intrusion sensor readings to the Spring Boot backend.
"""
import argparse
import os
import random
import time
import requests


def build_reading(scenario: str) -> dict:
    if scenario == "intrusion":
        return {
            "atmId": "ATM-BLR-01",
            "location": "MG Road Branch, Bengaluru",
            "motionDetected": True,
            "doorOpen": True,
            "vibrationLevel": round(random.uniform(3.8, 5.5), 2),
            "temperatureC": round(random.uniform(27.0, 31.0), 1),
            "authorizedMaintenance": False,
            "sourceMode": "SIMULATED",
        }
    if scenario == "warning":
        return {
            "atmId": "ATM-BLR-01",
            "location": "MG Road Branch, Bengaluru",
            "motionDetected": True,
            "doorOpen": False,
            "vibrationLevel": round(random.uniform(1.6, 2.4), 2),
            "temperatureC": round(random.uniform(25.0, 27.5), 1),
            "authorizedMaintenance": False,
            "sourceMode": "SIMULATED",
        }
    return {
        "atmId": "ATM-BLR-01",
        "location": "MG Road Branch, Bengaluru",
        "motionDetected": random.choice([True, False]),
        "doorOpen": False,
        "vibrationLevel": round(random.uniform(0.05, 0.35), 2),
        "temperatureC": round(random.uniform(23.5, 25.5), 1),
        "authorizedMaintenance": False,
        "sourceMode": "SIMULATED",
    }


def main():
    parser = argparse.ArgumentParser(description="Simulate ESP32 ATM security sensor readings")
    parser.add_argument("--url", default=os.environ.get("BACKEND_URL", "http://localhost:8080/api/iot/readings"))
    parser.add_argument("--api-key", default=os.environ.get("IOT_API_KEY", "dev-iot-sensor-key-change-me"))
    parser.add_argument("--scenario", choices=["normal", "warning", "intrusion", "stream"], default="stream")
    parser.add_argument("--count", type=int, default=5, help="Number of readings in stream mode")
    parser.add_argument("--interval", type=float, default=2.0, help="Seconds between readings")
    args = parser.parse_args()

    headers = {"Content-Type": "application/json", "X-IoT-API-Key": args.api_key}

    if args.scenario != "stream":
        payload = build_reading(args.scenario)
        resp = requests.post(args.url, json=payload, headers=headers, timeout=5)
        print(f"Sent {args.scenario} reading -> HTTP {resp.status_code}: {resp.text}")
        return

    scenarios = ["normal", "normal", "warning", "intrusion", "normal"]
    for i in range(args.count):
        mode = scenarios[i % len(scenarios)]
        payload = build_reading(mode)
        try:
            resp = requests.post(args.url, json=payload, headers=headers, timeout=5)
            print(f"[{i + 1}/{args.count}] Scenario={mode} -> HTTP {resp.status_code}: {resp.text}")
        except requests.RequestException as exc:
            print(f"[{i + 1}/{args.count}] Backend unreachable ({exc}). Payload preview: {payload}")
        if i < args.count - 1:
            time.sleep(args.interval)


if __name__ == "__main__":
    main()

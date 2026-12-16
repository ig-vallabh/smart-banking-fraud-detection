# ESP32 Hardware Wiring Guide (ATM Security Module)

If you have physical hardware, wire the sensors to your **ESP32 DevKit V1** as shown below.
If you do **not** have physical hardware, use `iot/simulator/atm_iot_simulator.py` or the **Simulate IoT** buttons inside the dashboard.

## Component List
1. **ESP32 DevKit V1** microcontroller
2. **HC-SR501 PIR Motion Sensor** (detects unusual human movement inside/behind the ATM booth)
3. **MC-38 Magnetic Reed Door Sensor** (detects unauthorized opening of the ATM cash/service cabinet)
4. Jumper wires & breadboard

## Pin Connections

| Component | Pin on Sensor | Connect to ESP32 Pin | Purpose |
| :--- | :--- | :--- | :--- |
| **PIR Motion Sensor (HC-SR501)** | `VCC` | `5V` (`VIN`) | Power supply |
| **PIR Motion Sensor (HC-SR501)** | `GND` | `GND` | Ground |
| **PIR Motion Sensor (HC-SR501)** | `OUT` | `GPIO 27` | Digital HIGH when motion detected |
| **Magnetic Door Sensor (MC-38)** | Wire 1 | `GPIO 26` | Configured with `INPUT_PULLUP` |
| **Magnetic Door Sensor (MC-38)** | Wire 2 | `GND` | Closed circuit = `LOW`, Open door = `HIGH` |
| **Onboard Status LED** | Internal | `GPIO 2` | Lights up when unauthorized door open occurs |

## Flashing Steps (Arduino IDE)
1. Install **ESP32 board support** in Arduino IDE (`Board Manager` → search `esp32 by Espressif Systems`).
2. Open `iot/esp32_atm_monitor/esp32_atm_monitor.ino`.
3. Update `WIFI_SSID`, `WIFI_PASSWORD`, and `BACKEND_URL` (use your laptop's IPv4 address from `ipconfig`).
4. Select board **DOIT ESP32 DEVKIT V1**, choose your COM port, and click **Upload**.
5. Open **Serial Monitor** (`115200` baud) to watch telemetry POSTs to Spring Boot.

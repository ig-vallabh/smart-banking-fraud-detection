/*
 * ESP32 Smart ATM Security Monitor
 * Sensors:
 *   - HC-SR501 PIR Motion Sensor -> GPIO 27
 *   - MC-38 Magnetic Door Sensor -> GPIO 26 (INPUT_PULLUP: HIGH = Door Open, LOW = Closed)
 *   - Alert LED / Buzzer         -> GPIO 2 (Built-in LED)
 *
 * Sends JSON telemetry to Java Spring Boot POST /api/iot/readings
 */

#include <WiFi.h>
#include <HTTPClient.h>

// Replace with your local Wi-Fi credentials before flashing to ESP32
const char* WIFI_SSID = "YOUR_WIFI_SSID";
const char* WIFI_PASSWORD = "YOUR_WIFI_PASSWORD";

// Replace with your PC's local IPv4 address (run `ipconfig` on Windows)
const char* BACKEND_URL = "http://192.168.1.100:8080/api/iot/readings";
const char* IOT_API_KEY = "dev-iot-sensor-key-change-me";

const char* ATM_ID = "ATM-BLR-01";
const char* ATM_LOCATION = "MG Road Branch, Bengaluru";

const int PIR_PIN = 27;
const int DOOR_PIN = 26;
const int ALERT_LED_PIN = 2;

unsigned long lastSentMs = 0;
const unsigned long SEND_INTERVAL_MS = 5000;

void setup() {
  Serial.begin(115200);
  pinMode(PIR_PIN, INPUT);
  pinMode(DOOR_PIN, INPUT_PULLUP);
  pinMode(ALERT_LED_PIN, OUTPUT);

  Serial.print("Connecting to WiFi");
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  Serial.println("\nWiFi connected! IP: " + WiFi.localIP().toString());
}

void loop() {
  int motionState = digitalRead(PIR_PIN);
  int doorState = digitalRead(DOOR_PIN); // HIGH when magnet separates (door opened)

  bool motionDetected = (motionState == HIGH);
  bool doorOpen = (doorState == HIGH);
  double vibrationLevel = doorOpen ? 4.1 : (motionDetected ? 0.45 : 0.12);

  digitalWrite(ALERT_LED_PIN, doorOpen ? HIGH : LOW);

  unsigned long now = millis();
  if (now - lastSentMs >= SEND_INTERVAL_MS || doorOpen) {
    lastSentMs = now;
    sendReading(motionDetected, doorOpen, vibrationLevel);
    if (doorOpen) {
      delay(2000); // Avoid flooding when door remains open
    }
  }
  delay(250);
}

void sendReading(bool motionDetected, bool doorOpen, double vibrationLevel) {
  if (WiFi.status() != WL_CONNECTED) {
    Serial.println("WiFi disconnected, skipping telemetry.");
    return;
  }

  HTTPClient http;
  http.begin(BACKEND_URL);
  http.addHeader("Content-Type", "application/json");
  http.addHeader("X-IoT-API-Key", IOT_API_KEY);

  String payload = "{";
  payload += "\"atmId\":\"" + String(ATM_ID) + "\",";
  payload += "\"location\":\"" + String(ATM_LOCATION) + "\",";
  payload += "\"motionDetected\":" + String(motionDetected ? "true" : "false") + ",";
  payload += "\"doorOpen\":" + String(doorOpen ? "true" : "false") + ",";
  payload += "\"vibrationLevel\":" + String(vibrationLevel, 2) + ",";
  payload += "\"temperatureC\":25.4,";
  payload += "\"authorizedMaintenance\":false,";
  payload += "\"sourceMode\":\"HARDWARE_ESP32\"";
  payload += "}";

  int httpCode = http.POST(payload);
  Serial.printf("POST /api/iot/readings -> HTTP %d\n", httpCode);
  if (httpCode > 0) {
    Serial.println(http.getString());
  }
  http.end();
}

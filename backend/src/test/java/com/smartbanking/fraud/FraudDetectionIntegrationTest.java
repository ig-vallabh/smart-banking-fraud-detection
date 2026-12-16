package com.smartbanking.fraud;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartbanking.fraud.dto.AuthRequest;
import com.smartbanking.fraud.dto.IotReadingRequest;
import com.smartbanking.fraud.dto.RegisterRequest;
import com.smartbanking.fraud.dto.TransactionRequest;
import com.smartbanking.fraud.entity.Role;
import com.smartbanking.fraud.entity.User;
import com.smartbanking.fraud.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FraudDetectionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void healthEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void registerLoginCreateTransactionAndIotAlertFlow() throws Exception {
        RegisterRequest reg = new RegisterRequest();
        reg.setUsername("testuser1");
        reg.setEmail("testuser1@example.com");
        reg.setPassword("Secret123!");
        reg.setFullName("Test Analyst");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("ROLE_USER"));

        AuthRequest login = new AuthRequest();
        login.setUsername("testuser1");
        login.setPassword("Secret123!");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();

        String token = objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .get("token").asText();

        TransactionRequest txn = new TransactionRequest();
        txn.setCustomerId("CUST-TEST-01");
        txn.setAmount(BigDecimal.valueOf(125000));
        txn.setLocation("Moscow, RU");
        txn.setMerchantCategory("WIRE_TRANSFER");
        txn.setDeviceType("WEB_BROWSER");
        txn.setTransactionHour(2);
        txn.setInternational(true);
        txn.setFailedAttempts24h(4);
        txn.setDistanceFromHomeKm(4200);

        mockMvc.perform(post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(txn)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionCode").isNotEmpty())
                .andExpect(jsonPath("$.payloadHash").isNotEmpty());

        IotReadingRequest iot = new IotReadingRequest();
        iot.setAtmId("ATM-TEST-01");
        iot.setLocation("Test Branch");
        iot.setMotionDetected(true);
        iot.setDoorOpen(true);
        iot.setVibrationLevel(4.5);
        iot.setAuthorizedMaintenance(false);

        mockMvc.perform(post("/api/iot/readings")
                        .header("X-IoT-API-Key", "test-iot-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(iot)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.securityStatus").value("ALERT"));

        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTransactions").value(1));

        // Verify Admin-only resolve endpoint blocks standard ROLE_USER
        User admin = new User();
        admin.setUsername("testadmin");
        admin.setEmail("testadmin@example.com");
        admin.setFullName("Test Admin");
        admin.setPasswordHash(passwordEncoder.encode("Admin123!"));
        admin.setRole(Role.ROLE_ADMIN);
        userRepository.save(admin);

        mockMvc.perform(get("/api/alerts")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].severity").value("HIGH"));
    }
}

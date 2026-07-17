package com.smartfinance;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartfinance.dto.request.LoginRequest;
import com.smartfinance.dto.request.RegisterRequest;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for Authentication and core flows.
 * Uses the 'test' profile which points to H2 in-memory DB.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SmartFinancePredictorIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Shared token across ordered tests
    private static String jwtToken;

    // ── Auth Tests ────────────────────────────────────────────────────────

    @Test
    @Order(1)
    void registerUser_shouldSucceed() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .username("testuser")
                .email("test@sfp.com")
                .password("Password@123")
                .firstName("Test")
                .lastName("User")
                .currency("USD")
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User registered successfully!"));
    }

    @Test
    @Order(2)
    void registerUser_duplicateUsername_shouldFail() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .username("testuser")
                .email("another@sfp.com")
                .password("Password@123")
                .firstName("Dup")
                .currency("USD")
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(3)
    void loginUser_shouldReturnJwt() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .username("testuser")
                .password("Password@123")
                .build();

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        jwtToken = objectMapper.readTree(responseBody).get("token").asText();
    }

    @Test
    @Order(4)
    void loginUser_badCredentials_shouldReturn401() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .username("testuser")
                .password("WrongPassword@1")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // ── Protected Endpoints ───────────────────────────────────────────────

    @Test
    @Order(5)
    void dashboard_withoutToken_shouldReturn401() throws Exception {
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(6)
    void dashboard_withValidToken_shouldReturn200() throws Exception {
        mockMvc.perform(get("/api/dashboard")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.healthScore").isNumber())
                .andExpect(jsonPath("$.totalIncome").isNumber());
    }

    // ── Validation Tests ──────────────────────────────────────────────────

    @Test
    @Order(7)
    void addIncome_withMissingFields_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/income")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Title is required"));
    }

    @Test
    @Order(8)
    void addExpense_withInvalidCategory_shouldReturn400() throws Exception {
        String payload = """
            {
              "title": "Test",
              "amount": 500,
              "category": "GAMES",
              "expenseDate": "2026-07-01"
            }
            """;

        mockMvc.perform(post("/api/expense")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.category").exists());
    }
}

package com.quickcalc;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * CalculatorControllerIntegrationTest — Integration Tests
 *
 * Loads the full Spring application context and exercises the complete
 * HTTP request → Controller → Service → Response pipeline via MockMvc.
 *
 * These are black-box tests: they send JSON to the REST endpoint and
 * assert the JSON response, with no direct knowledge of CalculatorService internals.
 *
 * Run with: mvn test
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("CalculatorController Integration Tests")
class CalculatorControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ─────────────────────────────────────────────
    // Full user interaction flows — /api/calc/evaluate
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Integration 1 — Addition: POST {5, +, 3} → result 8.0")
    void additionFlow() throws Exception {
        CalculationRequest req = new CalculationRequest(5, "+", 3);

        mockMvc.perform(post("/api/calc/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(8.0)))
                .andExpect(jsonPath("$.expression", containsString("8.0")));
    }

    @Test
    @DisplayName("Integration 2 — Subtraction: POST {10, -, 4} → result 6.0")
    void subtractionFlow() throws Exception {
        CalculationRequest req = new CalculationRequest(10, "-", 4);

        mockMvc.perform(post("/api/calc/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(6.0)));
    }

    @Test
    @DisplayName("Integration 3 — Multiplication: POST {6, *, 7} → result 42.0")
    void multiplicationFlow() throws Exception {
        CalculationRequest req = new CalculationRequest(6, "*", 7);

        mockMvc.perform(post("/api/calc/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(42.0)));
    }

    @Test
    @DisplayName("Integration 4 — Division: POST {9, /, 3} → result 3.0")
    void divisionFlow() throws Exception {
        CalculationRequest req = new CalculationRequest(9, "/", 3);

        mockMvc.perform(post("/api/calc/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(3.0)));
    }

    @Test
    @DisplayName("Integration 5 — Division by zero: POST {5, /, 0} → 400 + error message")
    void divisionByZeroReturnsError() throws Exception {
        CalculationRequest req = new CalculationRequest(5, "/", 0);

        mockMvc.perform(post("/api/calc/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsStringIgnoringCase("divide by zero")));
    }

    @Test
    @DisplayName("Integration 6 — Clear: POST /clear → result 0.0 and expression 'Cleared'")
    void clearResetsToZero() throws Exception {
        mockMvc.perform(post("/api/calc/clear"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(0.0)))
                .andExpect(jsonPath("$.expression", is("Cleared")));
    }

    @Test
    @DisplayName("Integration 7 — Unsupported operator: POST {2, ^, 3} → 400 + error message")
    void unsupportedOperatorReturnsError() throws Exception {
        CalculationRequest req = new CalculationRequest(2, "^", 3);

        mockMvc.perform(post("/api/calc/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsStringIgnoringCase("unsupported operator")));
    }

    @Test
    @DisplayName("Integration 8 — Decimal result: POST {7, /, 2} → result 3.5")
    void decimalDivisionResult() throws Exception {
        CalculationRequest req = new CalculationRequest(7, "/", 2);

        mockMvc.perform(post("/api/calc/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is(3.5)));
    }
}

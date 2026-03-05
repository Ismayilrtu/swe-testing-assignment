package com.quickcalc;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * CalculatorController
 *
 * REST API layer for Quick-Calc.
 * Exposes two endpoints:
 *   POST /api/calc/evaluate  — perform a calculation
 *   POST /api/calc/clear     — reset state (returns zero)
 *
 * This is the "input layer" tested by integration tests via MockMvc.
 */
@RestController
@RequestMapping("/api/calc")
public class CalculatorController {

    private final CalculatorService calculatorService;

    public CalculatorController(CalculatorService calculatorService) {
        this.calculatorService = calculatorService;
    }

    /**
     * Evaluate a calculation.
     * Request body: { "a": 5, "operator": "+", "b": 3 }
     * Response:     { "result": 8.0, "expression": "5.0 + 3.0 = 8.0" }
     */
    @PostMapping("/evaluate")
    public ResponseEntity<CalculationResponse> evaluate(
            @RequestBody CalculationRequest request) {
        try {
            double result = calculatorService.evaluate(
                    request.getA(), request.getOperator(), request.getB()
            );
            String expr = request.getA() + " " + request.getOperator()
                    + " " + request.getB() + " = " + result;
            return ResponseEntity.ok(new CalculationResponse(result, expr));
        } catch (ArithmeticException | IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new CalculationResponse(e.getMessage()));
        }
    }

    /**
     * Clear — resets the calculator state to zero.
     * Response: { "result": 0.0, "expression": "Cleared" }
     */
    @PostMapping("/clear")
    public ResponseEntity<CalculationResponse> clear() {
        return ResponseEntity.ok(new CalculationResponse(0.0, "Cleared"));
    }
}

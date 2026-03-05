package com.quickcalc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CalculatorServiceTest — Unit Tests
 *
 * Tests every method of CalculatorService in complete isolation.
 * No Spring context is loaded — the service is instantiated directly with new.
 *
 * Run with: mvn test
 */
@DisplayName("CalculatorService Unit Tests")
class CalculatorServiceTest {

    private CalculatorService calculator;

    @BeforeEach
    void setUp() {
        calculator = new CalculatorService();
    }

    // ─────────────────────────────────────────────
    // Addition
    // ─────────────────────────────────────────────
    @Nested
    @DisplayName("add()")
    class AdditionTests {

        @Test
        @DisplayName("adds two positive integers: 5 + 3 = 8")
        void addTwoPositiveIntegers() {
            assertEquals(8.0, calculator.add(5, 3));
        }

        @Test
        @DisplayName("adds a positive and a negative number: 10 + (-4) = 6")
        void addPositiveAndNegative() {
            assertEquals(6.0, calculator.add(10, -4));
        }

        @Test
        @DisplayName("adds two negative numbers: (-7) + (-3) = -10")
        void addTwoNegatives() {
            assertEquals(-10.0, calculator.add(-7, -3));
        }

        @Test
        @DisplayName("adds decimal numbers: 0.1 + 0.2 ≈ 0.3")
        void addDecimals() {
            assertEquals(0.3, calculator.add(0.1, 0.2), 1e-9);
        }

        @Test
        @DisplayName("adds very large numbers: 1e15 + 1e15 = 2e15")
        void addLargeNumbers() {
            assertEquals(2e15, calculator.add(1e15, 1e15));
        }
    }

    // ─────────────────────────────────────────────
    // Subtraction
    // ─────────────────────────────────────────────
    @Nested
    @DisplayName("subtract()")
    class SubtractionTests {

        @Test
        @DisplayName("subtracts two positive integers: 10 - 4 = 6")
        void subtractBasic() {
            assertEquals(6.0, calculator.subtract(10, 4));
        }

        @Test
        @DisplayName("subtracts larger from smaller: 3 - 10 = -7")
        void subtractResultingInNegative() {
            assertEquals(-7.0, calculator.subtract(3, 10));
        }

        @Test
        @DisplayName("subtracts zero: 5 - 0 = 5")
        void subtractZero() {
            assertEquals(5.0, calculator.subtract(5, 0));
        }

        @Test
        @DisplayName("subtracts identical numbers: 7 - 7 = 0")
        void subtractIdentical() {
            assertEquals(0.0, calculator.subtract(7, 7));
        }
    }

    // ─────────────────────────────────────────────
    // Multiplication
    // ─────────────────────────────────────────────
    @Nested
    @DisplayName("multiply()")
    class MultiplicationTests {

        @Test
        @DisplayName("multiplies two positive integers: 6 × 7 = 42")
        void multiplyTwoPositives() {
            assertEquals(42.0, calculator.multiply(6, 7));
        }

        @Test
        @DisplayName("multiplies by zero: 99 × 0 = 0")
        void multiplyByZero() {
            assertEquals(0.0, calculator.multiply(99, 0));
        }

        @Test
        @DisplayName("multiplies two negatives: (-3) × (-4) = 12")
        void multiplyTwoNegatives() {
            assertEquals(12.0, calculator.multiply(-3, -4));
        }

        @Test
        @DisplayName("multiplies large numbers: 1000 × 1000 = 1,000,000")
        void multiplyLargeNumbers() {
            assertEquals(1_000_000.0, calculator.multiply(1000, 1000));
        }

        @Test
        @DisplayName("multiplies by -1 negates the value: 42 × -1 = -42")
        void multiplyByNegativeOne() {
            assertEquals(-42.0, calculator.multiply(42, -1));
        }
    }

    // ─────────────────────────────────────────────
    // Division
    // ─────────────────────────────────────────────
    @Nested
    @DisplayName("divide()")
    class DivisionTests {

        @Test
        @DisplayName("divides two integers: 12 / 3 = 4")
        void divideBasic() {
            assertEquals(4.0, calculator.divide(12, 3));
        }

        @Test
        @DisplayName("returns decimal result: 7 / 2 = 3.5")
        void divideReturnsDecimal() {
            assertEquals(3.5, calculator.divide(7, 2));
        }

        @Test
        @DisplayName("divides zero by a number: 0 / 5 = 0")
        void divideZeroByNumber() {
            assertEquals(0.0, calculator.divide(0, 5));
        }

        @Test
        @DisplayName("divides with negative dividend: (-9) / 3 = -3")
        void divideNegativeDividend() {
            assertEquals(-3.0, calculator.divide(-9, 3));
        }

        @Test
        @DisplayName("throws ArithmeticException when dividing by zero")
        void divideByZeroThrows() {
            ArithmeticException ex = assertThrows(
                    ArithmeticException.class,
                    () -> calculator.divide(5, 0)
            );
            assertEquals("Cannot divide by zero", ex.getMessage());
        }

        @Test
        @DisplayName("1 / 3 returns repeating decimal ≈ 0.3333")
        void divideRepeatingDecimal() {
            assertEquals(0.3333, calculator.divide(1, 3), 1e-4);
        }
    }

    // ─────────────────────────────────────────────
    // Evaluate dispatcher
    // ─────────────────────────────────────────────
    @Nested
    @DisplayName("evaluate()")
    class EvaluateTests {

        @Test
        @DisplayName("dispatches addition: 2 + 3 = 5")
        void evaluateAddition() {
            assertEquals(5.0, calculator.evaluate(2, "+", 3));
        }

        @Test
        @DisplayName("dispatches subtraction: 10 - 4 = 6")
        void evaluateSubtraction() {
            assertEquals(6.0, calculator.evaluate(10, "-", 4));
        }

        @Test
        @DisplayName("dispatches multiplication: 3 * 4 = 12")
        void evaluateMultiplication() {
            assertEquals(12.0, calculator.evaluate(3, "*", 4));
        }

        @Test
        @DisplayName("dispatches division: 10 / 2 = 5")
        void evaluateDivision() {
            assertEquals(5.0, calculator.evaluate(10, "/", 2));
        }

        @Test
        @DisplayName("throws IllegalArgumentException for unsupported operator")
        void evaluateUnsupportedOperator() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> calculator.evaluate(2, "^", 3)
            );
            assertTrue(ex.getMessage().contains("Unsupported operator"));
        }
    }
}

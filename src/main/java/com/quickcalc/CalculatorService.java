package com.quickcalc;

import org.springframework.stereotype.Service;

/**
 * CalculatorService
 *
 * Contains all core arithmetic logic for Quick-Calc.
 * Annotated as a Spring @Service so it can be injected into the controller
 * and independently instantiated in unit tests.
 *
 * All methods are stateless and pure — given the same inputs they always
 * return the same output, making them straightforward to unit-test.
 */
@Service
public class CalculatorService {

    /**
     * Adds two numbers.
     *
     * @param a first operand
     * @param b second operand
     * @return sum of a and b
     */
    public double add(double a, double b) {
        return a + b;
    }

    /**
     * Subtracts b from a.
     *
     * @param a first operand
     * @param b second operand
     * @return difference a - b
     */
    public double subtract(double a, double b) {
        return a - b;
    }

    /**
     * Multiplies two numbers.
     *
     * @param a first operand
     * @param b second operand
     * @return product of a and b
     */
    public double multiply(double a, double b) {
        return a * b;
    }

    /**
     * Divides a by b.
     * Throws ArithmeticException if b is zero.
     *
     * @param a dividend
     * @param b divisor
     * @return quotient a / b
     * @throws ArithmeticException if b == 0
     */
    public double divide(double a, double b) {
        if (b == 0) {
            throw new ArithmeticException("Cannot divide by zero");
        }
        return a / b;
    }

    /**
     * Evaluates a two-operand expression using the given operator.
     * Supported operators: +, -, *, /
     *
     * @param a        first operand
     * @param operator one of "+", "-", "*", "/"
     * @param b        second operand
     * @return result of the operation
     * @throws IllegalArgumentException if the operator is not supported
     */
    public double evaluate(double a, String operator, double b) {
        return switch (operator) {
            case "+" -> add(a, b);
            case "-" -> subtract(a, b);
            case "*" -> multiply(a, b);
            case "/" -> divide(a, b);
            default  -> throw new IllegalArgumentException(
                    "Unsupported operator: \"" + operator + "\""
            );
        };
    }
}

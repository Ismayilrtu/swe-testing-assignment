package com.quickcalc;

/**
 * CalculationResponse
 * Data Transfer Object returned to the client after a calculation.
 */
public class CalculationResponse {

    private double result;
    private String expression;
    private String error;

    public CalculationResponse() {}

    public CalculationResponse(double result, String expression) {
        this.result     = result;
        this.expression = expression;
    }

    public CalculationResponse(String error) {
        this.error = error;
    }

    public double getResult()             { return result; }
    public void   setResult(double r)     { this.result = r; }

    public String getExpression()             { return expression; }
    public void   setExpression(String expr)  { this.expression = expr; }

    public String getError()              { return error; }
    public void   setError(String error)  { this.error = error; }
}

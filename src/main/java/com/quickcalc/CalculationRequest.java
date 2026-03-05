package com.quickcalc;

/**
 * CalculationRequest
 * Data Transfer Object representing a calculation request from the client.
 */
public class CalculationRequest {

    private double a;
    private String operator;
    private double b;

    public CalculationRequest() {}

    public CalculationRequest(double a, String operator, double b) {
        this.a = a;
        this.operator = operator;
        this.b = b;
    }

    public double getA()              { return a; }
    public void   setA(double a)      { this.a = a; }

    public String getOperator()              { return operator; }
    public void   setOperator(String op)     { this.operator = op; }

    public double getB()              { return b; }
    public void   setB(double b)      { this.b = b; }
}

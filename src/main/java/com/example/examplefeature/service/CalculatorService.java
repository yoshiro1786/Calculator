package com.example.examplefeature.service;

import org.springframework.stereotype.Service;

@Service
public class CalculatorService {

    public double binary(double a, double b, String operator) {
        switch (operator) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "*":
                return a * b;
            case "/":
                if (b == 0) {
                    throw new ArithmeticException("Entry not valid");
                }
                return a / b;
            default:
                throw new IllegalArgumentException("Operator not supported: " + operator);
        }
    }

    public double unary(double value, String operator) {
        switch (operator) {
            case "sqrt":
                if (value < 0) {
                    throw new ArithmeticException("Entry not valid");
                }
                return Math.sqrt(value);
            case "square":
                return value * value;
            case "reciprocal":
                if (value == 0) {
                    throw new ArithmeticException("Entry not valid");
                }
                return 1.0 / value;
            case "negate":
                return -value;
            default:
                throw new IllegalArgumentException("Operator not supported: " + operator);
        }
    }

    public double percent(double base, double percent) {
        return base * (percent / 100.0);
    }
}

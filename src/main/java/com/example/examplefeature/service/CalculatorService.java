package com.example.examplefeature.service;

import org.springframework.stereotype.Service;

@Service
public class CalculatorService {

    /**
     * Operaciones binarias: a (op) b
     * op ∈ { "+", "-", "*", "/" }
     */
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
                    throw new ArithmeticException("División entre cero");
                }
                return a / b;
            default:
                throw new IllegalArgumentException("Operador no soportado: " + operator);
        }
    }

    /**
     * Operaciones unarias sobre un solo valor.
     * op ∈ { "sqrt", "square", "reciprocal", "negate" }
     */
    public double unary(double value, String operator) {
        switch (operator) {
            case "sqrt":
                if (value < 0) {
                    throw new ArithmeticException("Raíz de número negativo");
                }
                return Math.sqrt(value);
            case "square":
                return value * value;
            case "reciprocal":
                if (value == 0) {
                    throw new ArithmeticException("No existe el recíproco de 0");
                }
                return 1.0 / value;
            case "negate":
                return -value;
            default:
                throw new IllegalArgumentException("Operación unaria no soportada: " + operator);
        }
    }

    /**
     * Porcentaje: base * (percent / 100).
     * Ej: base = 200, percent = 10 → 20
     */
    public double percent(double base, double percent) {
        return base * (percent / 100.0);
    }
}

package com.example.examplefeature.logic;

import com.example.examplefeature.service.CalculatorService;

public class CalculatorState {

    private Double storedValue;
    private String pendingOperator;
    private boolean startNewNumber;
    private String displayText;
    private String expressionText;

    public CalculatorState() {
        clearAll();
    }

    public String getDisplayText() {
        return displayText;
    }

    public String getExpressionText() {
        return expressionText;
    }

    public void pressDigit(String digit) {
        if (startNewNumber || "0".equals(displayText)) {
            displayText = digit;
            startNewNumber = false;
        } else {
            displayText = displayText + digit;
        }
    }

    public void pressDot() {
        String current = displayText.replace(',', '.');
        if (startNewNumber) {
            displayText = "0.";
            startNewNumber = false;
        } else if (!current.contains(".")) {
            displayText = current + ".";
        } else {
            displayText = current;
        }
    }

    public void clearAll() {
        displayText = "0";
        expressionText = "";
        storedValue = null;
        pendingOperator = null;
        startNewNumber = true;
    }

    public void clearEntry() {
        displayText = "0";
        startNewNumber = true;
    }

    public void backspace() {
        if (startNewNumber) {
            return;
        }
        if (displayText.length() <= 1 || (displayText.length() == 2 && displayText.startsWith("-"))) {
            displayText = "0";
            startNewNumber = true;
        } else {
            displayText = displayText.substring(0, displayText.length() - 1);
        }
    }

    public void pressOperator(String operator, CalculatorService service) {
        double current = parseDisplay();
        if (storedValue == null) {
            storedValue = current;
        } else if (!startNewNumber && pendingOperator != null) {
            storedValue = service.binary(storedValue, current, pendingOperator);
            displayText = format(storedValue);
        }

        pendingOperator = operator;
        expressionText = format(storedValue) + " " + symbolFor(operator);
        startNewNumber = true;
    }

    public void pressEquals(CalculatorService service) {
        if (pendingOperator == null || storedValue == null || startNewNumber) {
            return;
        }

        double current = parseDisplay();
        double result = service.binary(storedValue, current, pendingOperator);

        expressionText = format(storedValue) + " " + symbolFor(pendingOperator)
                + " " + format(current) + " =";
        displayText = format(result);

        storedValue = result;
        pendingOperator = null;
        startNewNumber = true;
    }

    public void pressUnary(String op, CalculatorService service) {
        double current = parseDisplay();
        double result = service.unary(current, op);

        switch (op) {
            case "sqrt":
                expressionText = "√(" + format(current) + ")";
                break;
            case "square":
                expressionText = "sqr(" + format(current) + ")";
                break;
            case "reciprocal":
                expressionText = "1/(" + format(current) + ")";
                break;
            case "negate":
                break;
        }

        displayText = format(result);
        startNewNumber = true;
    }

    public void pressPercent(CalculatorService service) {
        if (storedValue == null || pendingOperator == null) {
            return;
        }

        double current = parseDisplay();
        double percentValue = service.percent(storedValue, current);

        displayText = format(percentValue);
        expressionText = format(storedValue) + " " + symbolFor(pendingOperator)
                + " " + format(percentValue);
        startNewNumber = true;
    }

    private double parseDisplay() {
        String text = displayText.replace(',', '.');
        return Double.parseDouble(text);
    }

    private String format(double value) {
        return Double.toString(value);
    }

    private String symbolFor(String operator) {
        switch (operator) {
            case "/":
                return "÷";
            case "*":
                return "×";
            default:
                return operator;
        }
    }
}

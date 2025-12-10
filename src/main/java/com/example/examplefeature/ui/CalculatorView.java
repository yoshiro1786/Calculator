package com.example.examplefeature.ui;

import com.example.base.ui.MainLayout;
import com.example.examplefeature.service.CalculatorService;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "calculadora", layout = MainLayout.class)
@PageTitle("Calculadora")
public class CalculatorView extends VerticalLayout {

    // Display de expresión (línea pequeña arriba: "1234 × 3 – 2468")
    private final Span expressionLabel = new Span();

    // Display principal (número grande)
    private final TextField display = new TextField();

    private final CalculatorService calculatorService;

    // Estado interno de la calculadora
    private Double storedValue = null; // valor acumulado
    private String pendingOperator = null; // operador pendiente (+, -, *, /)
    private boolean startNewNumber = true; // si el próximo dígito empieza número nuevo

    public CalculatorView(CalculatorService calculatorService) {
        this.calculatorService = calculatorService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        setDefaultHorizontalComponentAlignment(Alignment.CENTER);

        H2 title = new H2("ESTÁNDAR");

        // Estilo de la línea de expresión
        expressionLabel.getStyle().set("font-size", "0.9rem");
        expressionLabel.getStyle().set("color", "gray");
        expressionLabel.getStyle().set("min-height", "1.2em");

        // Config display principal
        display.setWidth("260px");
        display.setReadOnly(true); // 👈 solo pantalla, no se escribe texto directo
        display.getElement().setAttribute("autocomplete", "off");
        display.getElement().setAttribute("inputmode", "decimal");
        display.setAutoselect(true);
        display.getStyle().set("font-size", "2rem");
        display.getStyle().set("text-align", "right");
        display.setValue("0");
        display.focus();

        // Atajos de teclado
        initKeyboardShortcuts();

        Div buttonsGrid = createButtonsGrid();

        VerticalLayout top = new VerticalLayout();
        top.setPadding(false);
        top.setSpacing(false);
        top.setDefaultHorizontalComponentAlignment(Alignment.END);
        top.setWidth("260px");
        top.add(expressionLabel, display);

        add(title, top, buttonsGrid);
    }

    /**
     * Atajos de teclado: usa Key.of("...") para números y operadores,
     * y constantes Key.ENTER, Key.BACKSPACE, etc. para las especiales.
     */
    private void initKeyboardShortcuts() {
        // Dígitos 0-9 (tecla normal y numpad se reportan como "0"..."9")
        display.addKeyPressListener(Key.of("0"), e -> pressDigit("0"));
        display.addKeyPressListener(Key.of("1"), e -> pressDigit("1"));
        display.addKeyPressListener(Key.of("2"), e -> pressDigit("2"));
        display.addKeyPressListener(Key.of("3"), e -> pressDigit("3"));
        display.addKeyPressListener(Key.of("4"), e -> pressDigit("4"));
        display.addKeyPressListener(Key.of("5"), e -> pressDigit("5"));
        display.addKeyPressListener(Key.of("6"), e -> pressDigit("6"));
        display.addKeyPressListener(Key.of("7"), e -> pressDigit("7"));
        display.addKeyPressListener(Key.of("8"), e -> pressDigit("8"));
        display.addKeyPressListener(Key.of("9"), e -> pressDigit("9"));

        // Operadores
        display.addKeyPressListener(Key.of("+"), e -> pressOperator("+"));
        display.addKeyPressListener(Key.of("-"), e -> pressOperator("-"));
        display.addKeyPressListener(Key.of("*"), e -> pressOperator("*"));
        display.addKeyPressListener(Key.of("/"), e -> pressOperator("/"));

        // Punto / coma decimal
        display.addKeyPressListener(Key.of("."), e -> pressDot());
        display.addKeyPressListener(Key.of(","), e -> pressDot());

        // Igual / Enter
        display.addKeyPressListener(Key.ENTER, e -> pressEquals());

        // Borrar y limpiar
        display.addKeyPressListener(Key.BACKSPACE, e -> backspace());
        display.addKeyPressListener(Key.DELETE, e -> clearEntry());
        display.addKeyPressListener(Key.ESCAPE, e -> clearAll());
    }

    private Div createButtonsGrid() {
        Div container = new Div();
        container.getStyle().set("display", "inline-block");

        VerticalLayout rows = new VerticalLayout();
        rows.setPadding(false);
        rows.setSpacing(false);

        // Fila 1: % √ x² 1/x
        rows.add(row(
                createButton("%", this::pressPercent),
                createButton("√", () -> pressUnary("sqrt")),
                createButton("x²", () -> pressUnary("square")),
                createButton("1/x", () -> pressUnary("reciprocal"))));

        // Fila 2: CE C ⌫ ÷
        rows.add(row(
                createButton("CE", this::clearEntry),
                createButton("C", this::clearAll),
                createButton("⌫", this::backspace),
                createButton("÷", () -> pressOperator("/"))));

        // Fila 3: 7 8 9 ×
        rows.add(row(
                createButton("7", () -> pressDigit("7")),
                createButton("8", () -> pressDigit("8")),
                createButton("9", () -> pressDigit("9")),
                createButton("×", () -> pressOperator("*"))));

        // Fila 4: 4 5 6 -
        rows.add(row(
                createButton("4", () -> pressDigit("4")),
                createButton("5", () -> pressDigit("5")),
                createButton("6", () -> pressDigit("6")),
                createButton("-", () -> pressOperator("-"))));

        // Fila 5: 1 2 3 +
        rows.add(row(
                createButton("1", () -> pressDigit("1")),
                createButton("2", () -> pressDigit("2")),
                createButton("3", () -> pressDigit("3")),
                createButton("+", () -> pressOperator("+"))));

        // Fila 6: +/- 0 . =
        rows.add(row(
                createButton("+/-", () -> pressUnary("negate")),
                createButton("0", () -> pressDigit("0")),
                createButton(",", this::pressDot),
                createWideButton("=", this::pressEquals)));

        container.add(rows);
        return container;
    }

    private HorizontalLayout row(Button... buttons) {
        HorizontalLayout row = new HorizontalLayout(buttons);
        row.setSpacing(true);
        return row;
    }

    private Button createButton(String text, Runnable action) {
        Button btn = new Button(text, e -> {
            action.run();
            display.focus();
        });
        btn.setWidth("60px");
        btn.setHeight("50px");
        return btn;
    }

    private Button createWideButton(String text, Runnable action) {
        Button btn = new Button(text, e -> {
            action.run();
            display.focus();
        });
        btn.setWidth("130px");
        btn.setHeight("50px");
        return btn;
    }

    // ================= LÓGICA DE UI (sin cálculos, solo estado) =================

    private void pressDigit(String digit) {
        String current = display.getValue();

        if (startNewNumber || current.equals("0")) {
            display.setValue(digit);
            startNewNumber = false;
        } else {
            display.setValue(current + digit);
        }
    }

    private void pressDot() {
        String current = display.getValue().replace(',', '.');
        if (startNewNumber) {
            display.setValue("0.");
            startNewNumber = false;
        } else if (!current.contains(".")) {
            display.setValue(current + ".");
        }
    }

    private void clearAll() {
        display.setValue("0");
        expressionLabel.setText("");
        storedValue = null;
        pendingOperator = null;
        startNewNumber = true;
    }

    private void clearEntry() {
        display.setValue("0");
        startNewNumber = true;
    }

    private void backspace() {
        if (startNewNumber) {
            return;
        }
        String current = display.getValue();
        if (current.length() <= 1 || (current.length() == 2 && current.startsWith("-"))) {
            display.setValue("0");
            startNewNumber = true;
        } else {
            display.setValue(current.substring(0, current.length() - 1));
        }
    }

    private void pressOperator(String operator) {
        try {
            double current = parseDisplay();
            if (storedValue == null) {
                storedValue = current;
            } else if (!startNewNumber && pendingOperator != null) {
                storedValue = calculatorService.binary(storedValue, current, pendingOperator);
                display.setValue(format(storedValue));
            }

            pendingOperator = operator;
            expressionLabel.setText(format(storedValue) + " " + symbolFor(operator));
            startNewNumber = true;
        } catch (NumberFormatException ex) {
            Notification.show("Número inválido");
        } catch (ArithmeticException ex) {
            Notification.show(ex.getMessage());
            clearAll();
        }
    }

    private void pressEquals() {
        if (pendingOperator == null || storedValue == null || startNewNumber) {
            return;
        }

        try {
            double current = parseDisplay();
            double result = calculatorService.binary(storedValue, current, pendingOperator);

            expressionLabel.setText(
                    format(storedValue) + " " + symbolFor(pendingOperator) + " " + format(current) + " =");
            display.setValue(format(result));

            storedValue = result;
            pendingOperator = null;
            startNewNumber = true;
        } catch (NumberFormatException ex) {
            Notification.show("Número inválido");
        } catch (ArithmeticException ex) {
            Notification.show(ex.getMessage());
            clearAll();
        }
    }

    private void pressUnary(String op) {
        try {
            double current = parseDisplay();
            double result = calculatorService.unary(current, op);

            switch (op) {
                case "sqrt":
                    expressionLabel.setText("√(" + format(current) + ")");
                    break;
                case "square":
                    expressionLabel.setText("sqr(" + format(current) + ")");
                    break;
                case "reciprocal":
                    expressionLabel.setText("1/(" + format(current) + ")");
                    break;
                case "negate":
                    // no cambiamos expresión, solo signo
                    break;
            }

            display.setValue(format(result));
            startNewNumber = true;
        } catch (NumberFormatException ex) {
            Notification.show("Número inválido");
        } catch (ArithmeticException ex) {
            Notification.show(ex.getMessage());
        }
    }

    private void pressPercent() {
        if (storedValue == null || pendingOperator == null) {
            return;
        }

        try {
            double current = parseDisplay();
            double percentValue = calculatorService.percent(storedValue, current);
            display.setValue(format(percentValue));
            expressionLabel.setText(
                    format(storedValue) + " " + symbolFor(pendingOperator) + " " + format(percentValue));
            startNewNumber = true;
        } catch (NumberFormatException ex) {
            Notification.show("Número inválido");
        }
    }

    // ================= Helpers =================

    private double parseDisplay() {
        String text = display.getValue().replace(',', '.');
        return Double.parseDouble(text);
    }

    private String format(double value) {
        // Se puede mejorar para quitar ".0" o poner separadores de miles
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

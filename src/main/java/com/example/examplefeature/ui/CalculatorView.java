package com.example.examplefeature.ui;

import com.example.examplefeature.logic.CalculatorState;
import com.example.examplefeature.service.CalculatorService;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
//import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("")
@PageTitle("Calculator")
public class CalculatorView extends VerticalLayout {

    private final Span expressionLabel = new Span();
    private final TextField display = new TextField();

    private final CalculatorService calculatorService;
    private final CalculatorState state = new CalculatorState();

    public CalculatorView(CalculatorService calculatorService) {
        this.calculatorService = calculatorService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        setJustifyContentMode(JustifyContentMode.CENTER);
        setAlignItems(Alignment.CENTER);

        // H2 title = new H2("CALCULATOR");

        expressionLabel.getStyle().set("font-size", "0.9rem");
        expressionLabel.getStyle().set("color", "gray");
        expressionLabel.getStyle().set("min-height", "1.2em");

        display.setWidth("260px");
        display.setReadOnly(true);
        display.getElement().setAttribute("autocomplete", "off");
        display.getElement().setAttribute("inputmode", "decimal");
        display.setAutoselect(true);
        display.getStyle().set("font-size", "2rem");
        display.getStyle().set("text-align", "right");
        display.focus();

        refreshUI();

        initKeyboardShortcuts();

        Div buttonsGrid = createButtonsGrid();

        VerticalLayout top = new VerticalLayout();
        top.setPadding(false);
        top.setSpacing(false);
        top.setDefaultHorizontalComponentAlignment(Alignment.END);
        top.setWidth("260px");
        top.add(expressionLabel, display);

        add(top, buttonsGrid);
    }

    private void initKeyboardShortcuts() {
        display.addKeyPressListener(Key.of("0"), e -> handleDigit("0"));
        display.addKeyPressListener(Key.of("1"), e -> handleDigit("1"));
        display.addKeyPressListener(Key.of("2"), e -> handleDigit("2"));
        display.addKeyPressListener(Key.of("3"), e -> handleDigit("3"));
        display.addKeyPressListener(Key.of("4"), e -> handleDigit("4"));
        display.addKeyPressListener(Key.of("5"), e -> handleDigit("5"));
        display.addKeyPressListener(Key.of("6"), e -> handleDigit("6"));
        display.addKeyPressListener(Key.of("7"), e -> handleDigit("7"));
        display.addKeyPressListener(Key.of("8"), e -> handleDigit("8"));
        display.addKeyPressListener(Key.of("9"), e -> handleDigit("9"));

        display.addKeyPressListener(Key.of("+"), e -> handleOperator("+"));
        display.addKeyPressListener(Key.of("-"), e -> handleOperator("-"));
        display.addKeyPressListener(Key.of("*"), e -> handleOperator("*"));
        display.addKeyPressListener(Key.of("/"), e -> handleOperator("/"));

        display.addKeyPressListener(Key.of("."), e -> handleDot());
        display.addKeyPressListener(Key.of(","), e -> handleDot());

        display.addKeyPressListener(Key.ENTER, e -> handleEquals());

        display.addKeyPressListener(Key.BACKSPACE, e -> handleBackspace());
        display.addKeyPressListener(Key.DELETE, e -> handleClearEntry());
        display.addKeyPressListener(Key.ESCAPE, e -> handleClearAll());
    }

    private Div createButtonsGrid() {
        Div container = new Div();
        container.getStyle().set("display", "inline-block");

        VerticalLayout rows = new VerticalLayout();
        rows.setPadding(false);
        rows.setSpacing(false);

        rows.add(row(
                createButton("%", this::handlePercent),
                createButton("√", () -> handleUnary("sqrt")),
                createButton("x²", () -> handleUnary("square")),
                createButton("1/x", () -> handleUnary("reciprocal"))));

        rows.add(row(
                createButton("CE", this::handleClearEntry),
                createButton("C", this::handleClearAll),
                createButton("⌫", this::handleBackspace),
                createButton("÷", () -> handleOperator("/"))));

        rows.add(row(
                createButton("7", () -> handleDigit("7")),
                createButton("8", () -> handleDigit("8")),
                createButton("9", () -> handleDigit("9")),
                createButton("×", () -> handleOperator("*"))));

        rows.add(row(
                createButton("4", () -> handleDigit("4")),
                createButton("5", () -> handleDigit("5")),
                createButton("6", () -> handleDigit("6")),
                createButton("-", () -> handleOperator("-"))));

        rows.add(row(
                createButton("1", () -> handleDigit("1")),
                createButton("2", () -> handleDigit("2")),
                createButton("3", () -> handleDigit("3")),
                createButton("+", () -> handleOperator("+"))));

        rows.add(row(
                createButton("+/-", () -> handleUnary("negate")),
                createButton("0", () -> handleDigit("0")),
                createButton(",", this::handleDot),
                createWideButton("=", this::handleEquals)));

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
        btn.setWidth("60px");
        btn.setHeight("50px");
        btn.getStyle().set("background-color", "#006CFF");
        btn.getStyle().set("color", "white");
        return btn;
    }

    private void handleDigit(String digit) {
        state.pressDigit(digit);
        refreshUI();
    }

    private void handleDot() {
        state.pressDot();
        refreshUI();
    }

    private void handleClearAll() {
        state.clearAll();
        refreshUI();
    }

    private void handleClearEntry() {
        state.clearEntry();
        refreshUI();
    }

    private void handleBackspace() {
        state.backspace();
        refreshUI();
    }

    private void handleOperator(String operator) {
        try {
            state.pressOperator(operator, calculatorService);
        } catch (NumberFormatException ex) {
            Notification.show("Number invalid");
            state.clearAll();
        } catch (ArithmeticException ex) {
            Notification.show(ex.getMessage());
            state.clearAll();
        }
        refreshUI();
    }

    private void handleEquals() {
        try {
            state.pressEquals(calculatorService);
        } catch (NumberFormatException ex) {
            Notification.show("Number invalid");
            state.clearAll();
        } catch (ArithmeticException ex) {
            Notification.show(ex.getMessage());
            state.clearAll();
        }
        refreshUI();
    }

    private void handleUnary(String op) {
        try {
            state.pressUnary(op, calculatorService);
        } catch (NumberFormatException ex) {
            Notification.show("Number invalid");
            state.clearAll();
        } catch (ArithmeticException ex) {
            Notification.show(ex.getMessage());
            state.clearAll();
        }
        refreshUI();
    }

    private void handlePercent() {
        try {
            state.pressPercent(calculatorService);
        } catch (NumberFormatException ex) {
            Notification.show("Number invalid");
            state.clearAll();
        }
        refreshUI();
    }

    private void refreshUI() {
        display.setValue(state.getDisplayText());
        expressionLabel.setText(state.getExpressionText());
    }
}

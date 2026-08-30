package com.calculator.ui;

import com.calculator.ui.components.ModernButton;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class KeypadPanel extends JPanel {

    private final Consumer<String> onButtonClick;
    private final List<ModernButton> allButtons = new ArrayList<>();
    private final Map<String, ModernButton> buttonMap = new HashMap<>();
    private JPanel standardGrid;
    private JPanel scientificGrid;
    private boolean isScientific = false;

    public KeypadPanel(Consumer<String> onButtonClick) {
        this.onButtonClick = onButtonClick;
        setLayout(new BorderLayout(8, 8));
        setOpaque(false);
        setBorder(new EmptyBorder(4, 4, 4, 4));

        buildStandardKeypad();
        buildScientificKeypad();

        add(standardGrid, BorderLayout.CENTER);
    }

    public void setScientificMode(boolean scientific) {
        this.isScientific = scientific;
        removeAll();
        if (scientific) {
            JPanel container = new JPanel(new GridLayout(1, 2, 8, 8));
            container.setOpaque(false);
            container.add(scientificGrid);
            container.add(standardGrid);
            add(container, BorderLayout.CENTER);
        } else {
            add(standardGrid, BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }

    public boolean isScientificMode() {
        return isScientific;
    }

    private void buildStandardKeypad() {
        standardGrid = new JPanel(new GridLayout(6, 4, 8, 8));
        standardGrid.setOpaque(false);

        // Row 1: Secondary / Quick ops
        addButton(standardGrid, "C", ModernButton.ButtonType.CLEAR);
        addButton(standardGrid, "( )", ModernButton.ButtonType.FUNCTION);
        addButton(standardGrid, "%", ModernButton.ButtonType.OPERATOR);
        addButton(standardGrid, "÷", ModernButton.ButtonType.OPERATOR);

        // Row 2: Sci quickies / 7 8 9
        addButton(standardGrid, "7", ModernButton.ButtonType.NUMBER);
        addButton(standardGrid, "8", ModernButton.ButtonType.NUMBER);
        addButton(standardGrid, "9", ModernButton.ButtonType.NUMBER);
        addButton(standardGrid, "×", ModernButton.ButtonType.OPERATOR);

        // Row 3: 4 5 6 -
        addButton(standardGrid, "4", ModernButton.ButtonType.NUMBER);
        addButton(standardGrid, "5", ModernButton.ButtonType.NUMBER);
        addButton(standardGrid, "6", ModernButton.ButtonType.NUMBER);
        addButton(standardGrid, "−", ModernButton.ButtonType.OPERATOR);

        // Row 4: 1 2 3 +
        addButton(standardGrid, "1", ModernButton.ButtonType.NUMBER);
        addButton(standardGrid, "2", ModernButton.ButtonType.NUMBER);
        addButton(standardGrid, "3", ModernButton.ButtonType.NUMBER);
        addButton(standardGrid, "+", ModernButton.ButtonType.OPERATOR);

        // Row 5: +/- 0 . =
        addButton(standardGrid, "±", ModernButton.ButtonType.SECONDARY);
        addButton(standardGrid, "0", ModernButton.ButtonType.NUMBER);
        addButton(standardGrid, ".", ModernButton.ButtonType.NUMBER);
        addButton(standardGrid, "=", ModernButton.ButtonType.ACCENT);

        // Row 6: Memory quick actions
        addButton(standardGrid, "√", ModernButton.ButtonType.FUNCTION);
        addButton(standardGrid, "x²", ModernButton.ButtonType.FUNCTION);
        addButton(standardGrid, "1/x", ModernButton.ButtonType.FUNCTION);
        addButton(standardGrid, "DEL", ModernButton.ButtonType.SECONDARY);
    }

    private void buildScientificKeypad() {
        scientificGrid = new JPanel(new GridLayout(6, 4, 8, 8));
        scientificGrid.setOpaque(false);

        // Row 1: Trig
        addButton(scientificGrid, "sin", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "cos", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "tan", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "DEG", ModernButton.ButtonType.SECONDARY);

        // Row 2: Inverse Trig
        addButton(scientificGrid, "asin", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "acos", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "atan", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "π", ModernButton.ButtonType.FUNCTION);

        // Row 3: Logs
        addButton(scientificGrid, "ln", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "log", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "log2", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "e", ModernButton.ButtonType.FUNCTION);

        // Row 4: Powers & Roots
        addButton(scientificGrid, "x^y", ModernButton.ButtonType.OPERATOR);
        addButton(scientificGrid, "x³", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "cbrt", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "n!", ModernButton.ButtonType.FUNCTION);

        // Row 5: Hyperbolic & Special
        addButton(scientificGrid, "sinh", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "cosh", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "tanh", ModernButton.ButtonType.FUNCTION);
        addButton(scientificGrid, "abs", ModernButton.ButtonType.FUNCTION);

        // Row 6: Memory row
        addButton(scientificGrid, "MC", ModernButton.ButtonType.SECONDARY);
        addButton(scientificGrid, "MR", ModernButton.ButtonType.SECONDARY);
        addButton(scientificGrid, "M+", ModernButton.ButtonType.SECONDARY);
        addButton(scientificGrid, "MS", ModernButton.ButtonType.SECONDARY);
    }

    private void addButton(JPanel parent, String text, ModernButton.ButtonType type) {
        ModernButton btn = new ModernButton(text, type);
        btn.addActionListener(e -> {
            if (onButtonClick != null) {
                onButtonClick.accept(text);
            }
        });
        allButtons.add(btn);
        buttonMap.put(text, btn);

        // Register helpful keyboard aliases
        if (text.equals("DEL")) {
            buttonMap.put("⌫", btn);
            buttonMap.put("Backspace", btn);
        } else if (text.equals("−")) {
            buttonMap.put("-", btn);
        } else if (text.equals("×")) {
            buttonMap.put("*", btn);
        } else if (text.equals("÷")) {
            buttonMap.put("/", btn);
        } else if (text.equals("=")) {
            buttonMap.put("Enter", btn);
        } else if (text.equals("C")) {
            buttonMap.put("Escape", btn);
        } else if (text.equals("( )")) {
            buttonMap.put("(", btn);
            buttonMap.put(")", btn);
        } else if (text.equals("x^y")) {
            buttonMap.put("^", btn);
        } else if (text.equals("n!")) {
            buttonMap.put("!", btn);
        } else if (text.equals("√")) {
            buttonMap.put("sqrt", btn);
        }

        parent.add(btn);
    }

    public void highlightButton(String action) {
        ModernButton btn = buttonMap.get(action);
        if (btn != null && btn.isShowing()) {
            btn.triggerPressAnimation();
        }
    }

    public void updateTheme() {
        for (ModernButton btn : allButtons) {
            btn.repaint();
        }
        repaint();
    }
}

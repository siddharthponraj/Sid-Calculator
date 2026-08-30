package com.calculator.ui;

import com.calculator.engine.ExpressionParser;
import com.calculator.engine.ScientificMath;
import com.calculator.model.CalculationHistory;
import com.calculator.model.HistoryItem;
import com.calculator.ui.components.ModernButton;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class CalculatorFrame extends JFrame {

    private final ExpressionParser parser = new ExpressionParser(true);
    private final CalculationHistory history = new CalculationHistory();

    private final DisplayPanel displayPanel;
    private final KeypadPanel keypadPanel;
    private final HistoryPanel historyPanel;

    private final ModernButton modeToggleBtn;
    private final ModernButton themeToggleBtn;
    private final ModernButton historyToggleBtn;

    private final StringBuilder currentExpr = new StringBuilder();
    private boolean isResultCalculated = false;
    private double memoryValue = 0.0;
    private boolean hasMemory = false;
    private boolean isHistoryVisible = false;

    public CalculatorFrame() {
        super("Sid - Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(380, 580));
        setSize(420, 620);
        setLocationRelativeTo(null);

        // Main background panel
        JPanel rootPanel = new JPanel(new BorderLayout(0, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.getBg());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        rootPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(rootPanel);

        // Header toolbar
        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setOpaque(false);

        modeToggleBtn = new ModernButton("Scientific", ModernButton.ButtonType.SECONDARY, 10);
        modeToggleBtn.setPreferredSize(new Dimension(100, 32));
        modeToggleBtn.setFont(Theme.FONT_SMALL);
        modeToggleBtn.addActionListener(e -> toggleScientificMode());

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightTools.setOpaque(false);

        themeToggleBtn = new ModernButton("Dark Mode", ModernButton.ButtonType.SECONDARY, 10);
        themeToggleBtn.setPreferredSize(new Dimension(95, 32));
        themeToggleBtn.setFont(Theme.FONT_SMALL);
        themeToggleBtn.addActionListener(e -> toggleTheme());

        historyToggleBtn = new ModernButton("History", ModernButton.ButtonType.SECONDARY, 10);
        historyToggleBtn.setPreferredSize(new Dimension(85, 32));
        historyToggleBtn.setFont(Theme.FONT_SMALL);
        historyToggleBtn.addActionListener(e -> toggleHistory());

        rightTools.add(themeToggleBtn);
        rightTools.add(historyToggleBtn);

        toolbar.add(modeToggleBtn, BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);

        // Center calculation area
        displayPanel = new DisplayPanel();
        keypadPanel = new KeypadPanel(this::handleButtonAction);
        historyPanel = new HistoryPanel(history, this::loadHistoryItem);
        historyPanel.setPreferredSize(new Dimension(240, 0));

        JPanel calcArea = new JPanel(new BorderLayout(0, 10));
        calcArea.setOpaque(false);
        calcArea.add(displayPanel, BorderLayout.NORTH);
        calcArea.add(keypadPanel, BorderLayout.CENTER);

        rootPanel.add(toolbar, BorderLayout.NORTH);
        rootPanel.add(calcArea, BorderLayout.CENTER);

        setupKeyboardShortcuts();
        updateDisplay();
    }

    private void handleButtonAction(String action) {
        try {
            switch (action) {
                case "0": case "1": case "2": case "3": case "4":
                case "5": case "6": case "7": case "8": case "9":
                    appendDigit(action);
                    break;
                case ".":
                    appendDecimal();
                    break;
                case "+": case "−": case "×": case "÷": case "%":
                    appendOperator(action);
                    break;
                case "=":
                    calculateResult();
                    break;
                case "C":
                    clearAll();
                    break;
                case "⌫": case "DEL":
                    backspace();
                    break;
                case "±":
                    toggleSign();
                    break;
                case "( )":
                    appendParenthesis();
                    break;
                case "√":
                    appendFunction("sqrt(");
                    break;
                case "x²":
                    appendPower("^2");
                    break;
                case "x³":
                    appendPower("^3");
                    break;
                case "x^y":
                    appendOperator("^");
                    break;
                case "1/x":
                    wrapReciprocal();
                    break;
                case "sin": case "cos": case "tan":
                case "asin": case "acos": case "atan":
                case "sinh": case "cosh": case "tanh":
                case "ln": case "log": case "log2":
                    appendFunction(action + "(");
                    break;
                case "∛x": case "cbrt":
                    appendFunction("cbrt(");
                    break;
                case "|x|": case "abs":
                    appendFunction("abs(");
                    break;
                case "n!":
                    appendFactorial();
                    break;
                case "π":
                    appendConstant("π");
                    break;
                case "e":
                    appendConstant("e");
                    break;
                case "DEG":
                    toggleAngleMode();
                    break;
                case "MC":
                    memoryClear();
                    break;
                case "MR":
                    memoryRecall();
                    break;
                case "M+":
                    memoryAdd();
                    break;
                case "MS":
                    memoryStore();
                    break;
                default:
                    break;
            }
        } catch (Exception ex) {
            displayPanel.setResult("Error");
            isResultCalculated = true;
        }
    }

    private void appendDigit(String digit) {
        if (isResultCalculated) {
            currentExpr.setLength(0);
            isResultCalculated = false;
        }
        currentExpr.append(digit);
        updateDisplay();
    }

    private void appendDecimal() {
        if (isResultCalculated) {
            currentExpr.setLength(0);
            currentExpr.append("0.");
            isResultCalculated = false;
        } else {
            if (currentExpr.length() == 0 || isLastCharOperator()) {
                currentExpr.append("0.");
            } else {
                currentExpr.append(".");
            }
        }
        updateDisplay();
    }

    private void appendOperator(String op) {
        if (isResultCalculated) {
            isResultCalculated = false;
        }
        if (currentExpr.length() == 0) {
            if (op.equals("−") || op.equals("-")) {
                currentExpr.append("-");
            } else {
                currentExpr.append("0 ").append(op).append(" ");
            }
        } else {
            if (isLastCharOperator()) {
                // Replace previous operator
                trimTrailingWhitespace();
                int lastIndex = currentExpr.length() - 1;
                if (lastIndex >= 0) {
                    currentExpr.deleteCharAt(lastIndex);
                    trimTrailingWhitespace();
                }
            }
            currentExpr.append(" ").append(op).append(" ");
        }
        updateDisplay();
    }

    private void appendFunction(String func) {
        if (isResultCalculated) {
            currentExpr.setLength(0);
            isResultCalculated = false;
        }
        currentExpr.append(func);
        updateDisplay();
    }

    private void appendConstant(String c) {
        if (isResultCalculated) {
            currentExpr.setLength(0);
            isResultCalculated = false;
        }
        currentExpr.append(c);
        updateDisplay();
    }

    private void appendPower(String power) {
        if (isResultCalculated) {
            isResultCalculated = false;
        }
        if (currentExpr.length() > 0) {
            currentExpr.append(power);
            updateDisplay();
        }
    }

    private void wrapReciprocal() {
        if (currentExpr.length() > 0) {
            String exprStr = currentExpr.toString();
            currentExpr.setLength(0);
            currentExpr.append("1/(").append(exprStr).append(")");
            updateDisplay();
        }
    }

    private void appendFactorial() {
        if (currentExpr.length() > 0 && !isLastCharOperator()) {
            currentExpr.append("!");
            updateDisplay();
        }
    }

    private void appendParenthesis() {
        if (isResultCalculated) {
            currentExpr.setLength(0);
            isResultCalculated = false;
        }
        int openCount = 0;
        int closeCount = 0;
        for (int i = 0; i < currentExpr.length(); i++) {
            if (currentExpr.charAt(i) == '(') openCount++;
            else if (currentExpr.charAt(i) == ')') closeCount++;
        }

        if (openCount > closeCount && !isLastCharOperator() && currentExpr.length() > 0 && currentExpr.charAt(currentExpr.length() - 1) != '(') {
            currentExpr.append(")");
        } else {
            currentExpr.append("(");
        }
        updateDisplay();
    }

    private void toggleSign() {
        if (currentExpr.length() > 0) {
            String str = currentExpr.toString().trim();
            if (str.startsWith("-(")) {
                currentExpr.setLength(0);
                currentExpr.append(str.substring(2, str.length() - 1));
            } else if (str.startsWith("-")) {
                currentExpr.setLength(0);
                currentExpr.append(str.substring(1));
            } else {
                currentExpr.setLength(0);
                currentExpr.append("-(").append(str).append(")");
            }
            updateDisplay();
        }
    }

    private void backspace() {
        if (isResultCalculated) {
            clearAll();
            return;
        }
        if (currentExpr.length() > 0) {
            trimTrailingWhitespace();
            // Check if deleting a multi-character function name like 'sin(' or 'sqrt('
            int lastIndex = currentExpr.length() - 1;
            if (currentExpr.charAt(lastIndex) == '(') {
                int j = lastIndex - 1;
                while (j >= 0 && Character.isLetter(currentExpr.charAt(j))) {
                    j--;
                }
                currentExpr.delete(j + 1, currentExpr.length());
            } else {
                currentExpr.deleteCharAt(lastIndex);
            }
            trimTrailingWhitespace();
            updateDisplay();
        }
    }

    private void clearAll() {
        currentExpr.setLength(0);
        displayPanel.setExpression("");
        displayPanel.setResult("0");
        isResultCalculated = false;
    }

    private void calculateResult() {
        if (currentExpr.length() == 0) return;

        String exprString = currentExpr.toString();
        try {
            double res = parser.evaluate(exprString);
            String formattedResult = ScientificMath.formatResult(res);

            displayPanel.setExpression(exprString + " =");
            displayPanel.setResult(formattedResult);

            history.addItem(exprString, formattedResult);

            currentExpr.setLength(0);
            currentExpr.append(formattedResult);
            isResultCalculated = true;
        } catch (Exception e) {
            displayPanel.setExpression(exprString + " =");
            displayPanel.setResult(e.getMessage() != null && e.getMessage().contains("zero") ? "Cannot divide by 0" : "Invalid Expression");
            isResultCalculated = true;
        }
    }

    private void toggleAngleMode() {
        boolean nextDeg = !parser.isDegrees();
        parser.setDegrees(nextDeg);
        displayPanel.setAngleMode(nextDeg);
    }

    private void memoryStore() {
        try {
            if (currentExpr.length() > 0) {
                double val = parser.evaluate(currentExpr.toString());
                memoryValue = val;
                hasMemory = true;
                displayPanel.setMemoryActive(true);
            }
        } catch (Exception ignored) {}
    }

    private void memoryRecall() {
        if (hasMemory) {
            if (isResultCalculated) {
                currentExpr.setLength(0);
                isResultCalculated = false;
            }
            currentExpr.append(ScientificMath.formatResult(memoryValue));
            updateDisplay();
        }
    }

    private void memoryAdd() {
        try {
            if (currentExpr.length() > 0) {
                double val = parser.evaluate(currentExpr.toString());
                memoryValue += val;
                hasMemory = true;
                displayPanel.setMemoryActive(true);
            }
        } catch (Exception ignored) {}
    }

    private void memoryClear() {
        memoryValue = 0.0;
        hasMemory = false;
        displayPanel.setMemoryActive(false);
    }

    private void toggleScientificMode() {
        boolean isSci = !keypadPanel.isScientificMode();
        keypadPanel.setScientificMode(isSci);
        modeToggleBtn.setText(isSci ? "Standard" : "Scientific");
        if (isSci) {
            setSize(isHistoryVisible ? 840 : 620, 640);
        } else {
            setSize(isHistoryVisible ? 640 : 420, 620);
        }
        setLocationRelativeTo(null);
    }

    private void toggleHistory() {
        isHistoryVisible = !isHistoryVisible;
        JPanel root = (JPanel) getContentPane();
        if (isHistoryVisible) {
            root.add(historyPanel, BorderLayout.EAST);
            setSize(getWidth() + 220, getHeight());
        } else {
            root.remove(historyPanel);
            setSize(getWidth() - 220, getHeight());
        }
        root.revalidate();
        root.repaint();
    }

    private void toggleTheme() {
        Theme.Mode nextMode = Theme.getMode() == Theme.Mode.DARK ? Theme.Mode.LIGHT : Theme.Mode.DARK;
        Theme.setMode(nextMode);
        themeToggleBtn.setText(nextMode == Theme.Mode.DARK ? "Light Mode" : "Dark Mode");

        displayPanel.updateTheme();
        keypadPanel.updateTheme();
        historyPanel.updateTheme();
        repaint();
    }

    private void loadHistoryItem(HistoryItem item) {
        currentExpr.setLength(0);
        currentExpr.append(item.getResult());
        displayPanel.setExpression(item.getExpression() + " =");
        displayPanel.setResult(item.getResult());
        isResultCalculated = true;
    }

    private void updateDisplay() {
        String text = currentExpr.toString();
        if (text.isEmpty()) {
            displayPanel.setResult("0");
        } else {
            displayPanel.setResult(text);
        }
    }

    private boolean isLastCharOperator() {
        if (currentExpr.length() == 0) return false;
        String s = currentExpr.toString().trim();
        if (s.isEmpty()) return false;
        char c = s.charAt(s.length() - 1);
        return c == '+' || c == '-' || c == '−' || c == '*' || c == '×' || c == '/' || c == '÷' || c == '^' || c == '%';
    }

    private void trimTrailingWhitespace() {
        while (currentExpr.length() > 0 && Character.isWhitespace(currentExpr.charAt(currentExpr.length() - 1))) {
            currentExpr.deleteCharAt(currentExpr.length() - 1);
        }
    }

    private void setupKeyboardShortcuts() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() != KeyEvent.KEY_PRESSED) {
                return false;
            }

            // Shortcuts with Ctrl
            if (e.isControlDown()) {
                if (e.getKeyCode() == KeyEvent.VK_C) {
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(displayPanel.getResult()), null);
                    return true;
                } else if (e.getKeyCode() == KeyEvent.VK_V) {
                    try {
                        String paste = (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
                        if (paste != null && !paste.trim().isEmpty()) {
                            currentExpr.append(paste.trim());
                            updateDisplay();
                        }
                    } catch (Exception ignored) {}
                    return true;
                } else if (e.getKeyCode() == KeyEvent.VK_H) {
                    toggleHistory();
                    return true;
                } else if (e.getKeyCode() == KeyEvent.VK_S) {
                    toggleScientificMode();
                    return true;
                } else if (e.getKeyCode() == KeyEvent.VK_T) {
                    toggleTheme();
                    return true;
                }
            }

            // Regular keys
            char c = e.getKeyChar();
            if (c >= '0' && c <= '9') {
                String digit = String.valueOf(c);
                keypadPanel.highlightButton(digit);
                appendDigit(digit);
                return true;
            }
            switch (c) {
                case '+':
                    keypadPanel.highlightButton("+");
                    appendOperator("+");
                    return true;
                case '-':
                    keypadPanel.highlightButton("−");
                    appendOperator("−");
                    return true;
                case '*':
                    keypadPanel.highlightButton("×");
                    appendOperator("×");
                    return true;
                case '/':
                    keypadPanel.highlightButton("÷");
                    appendOperator("÷");
                    return true;
                case '%':
                    keypadPanel.highlightButton("%");
                    appendOperator("%");
                    return true;
                case '^':
                    keypadPanel.highlightButton("^");
                    appendOperator("^");
                    return true;
                case '.':
                    keypadPanel.highlightButton(".");
                    appendDecimal();
                    return true;
                case '(':
                case ')':
                    keypadPanel.highlightButton("( )");
                    appendParenthesis();
                    return true;
                case '!':
                    keypadPanel.highlightButton("n!");
                    appendFactorial();
                    return true;
                case '=':
                    keypadPanel.highlightButton("=");
                    calculateResult();
                    return true;
            }

            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                keypadPanel.highlightButton("=");
                calculateResult();
                return true;
            } else if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                keypadPanel.highlightButton("DEL");
                backspace();
                return true;
            } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                keypadPanel.highlightButton("C");
                clearAll();
                return true;
            }

            return false;
        });
    }
}

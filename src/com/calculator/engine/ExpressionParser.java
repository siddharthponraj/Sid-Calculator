package com.calculator.engine;

import java.util.*;

public class ExpressionParser {

    private boolean isDegrees = true;

    private static final Set<String> FUNCTIONS = new HashSet<>(Arrays.asList(
        "sin", "cos", "tan", "asin", "acos", "atan",
        "sinh", "cosh", "tanh",
        "log", "ln", "log2",
        "sqrt", "cbrt", "abs", "exp", "floor", "ceil", "round", "fact"
    ));

    private static final Map<String, Double> CONSTANTS = new HashMap<>();
    static {
        CONSTANTS.put("pi", ScientificMath.PI);
        CONSTANTS.put("π", ScientificMath.PI);
        CONSTANTS.put("e", ScientificMath.E);
        CONSTANTS.put("phi", ScientificMath.PHI);
    }

    public ExpressionParser() {
    }

    public ExpressionParser(boolean isDegrees) {
        this.isDegrees = isDegrees;
    }

    public boolean isDegrees() {
        return isDegrees;
    }

    public void setDegrees(boolean degrees) {
        this.isDegrees = degrees;
    }

    public double evaluate(String expression) throws ArithmeticException, IllegalArgumentException {
        if (expression == null || expression.trim().isEmpty()) {
            return 0.0;
        }

        List<Token> tokens = tokenize(expression);
        if (tokens.isEmpty()) {
            return 0.0;
        }

        List<Token> rpn = toRpn(tokens);
        return evaluateRpn(rpn);
    }

    public List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();
        // Normalize symbols
        String expr = input.replace("×", "*")
                           .replace("÷", "/")
                           .replace("−", "-")
                           .replace("–", "-")
                           .trim();

        int i = 0;
        int n = expr.length();

        while (i < n) {
            char c = expr.charAt(i);

            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }

            // Check for numbers (including decimals)
            if (Character.isDigit(c) || (c == '.' && i + 1 < n && Character.isDigit(expr.charAt(i + 1)))) {
                StringBuilder sb = new StringBuilder();
                boolean hasDot = false;
                while (i < n) {
                    char ch = expr.charAt(i);
                    if (Character.isDigit(ch)) {
                        sb.append(ch);
                        i++;
                    } else if (ch == '.' && !hasDot) {
                        hasDot = true;
                        sb.append(ch);
                        i++;
                    } else {
                        break;
                    }
                }
                // Check for implicit multiplication with previous token: e.g. ) 5 -> ) * 5
                if (!tokens.isEmpty()) {
                    Token last = tokens.get(tokens.size() - 1);
                    if (last.getType() == Token.TokenType.RIGHT_PAREN || last.getType() == Token.TokenType.NUMBER) {
                        tokens.add(new Token(Token.TokenType.OPERATOR, "*"));
                    }
                }
                tokens.add(new Token(Token.TokenType.NUMBER, sb.toString()));
                continue;
            }

            // Check for identifiers (functions or constants)
            if (Character.isLetter(c) || c == 'π') {
                StringBuilder sb = new StringBuilder();
                while (i < n && (Character.isLetter(expr.charAt(i)) || Character.isDigit(expr.charAt(i)) || expr.charAt(i) == 'π')) {
                    sb.append(expr.charAt(i));
                    i++;
                }
                String ident = sb.toString().toLowerCase();

                // Check for implicit multiplication e.g., 2pi or 5sin(x) or (2)sin(x)
                if (!tokens.isEmpty()) {
                    Token last = tokens.get(tokens.size() - 1);
                    if (last.getType() == Token.TokenType.NUMBER || 
                        last.getType() == Token.TokenType.RIGHT_PAREN ||
                        CONSTANTS.containsKey(last.getValue().toLowerCase())) {
                        tokens.add(new Token(Token.TokenType.OPERATOR, "*"));
                    }
                }

                if (CONSTANTS.containsKey(ident)) {
                    tokens.add(new Token(Token.TokenType.NUMBER, String.valueOf(CONSTANTS.get(ident))));
                } else if (FUNCTIONS.contains(ident)) {
                    tokens.add(new Token(Token.TokenType.FUNCTION, ident));
                } else {
                    throw new IllegalArgumentException("Unknown identifier: " + ident);
                }
                continue;
            }

            // Operators & Parentheses
            if (c == '(') {
                // Check implicit multiplication: 2(3) -> 2*(3) or )( -> )*(
                if (!tokens.isEmpty()) {
                    Token last = tokens.get(tokens.size() - 1);
                    if (last.getType() == Token.TokenType.NUMBER || 
                        last.getType() == Token.TokenType.RIGHT_PAREN ||
                        CONSTANTS.containsKey(last.getValue().toLowerCase())) {
                        tokens.add(new Token(Token.TokenType.OPERATOR, "*"));
                    }
                }
                tokens.add(new Token(Token.TokenType.LEFT_PAREN, "("));
                i++;
                continue;
            }

            if (c == ')') {
                tokens.add(new Token(Token.TokenType.RIGHT_PAREN, ")"));
                i++;
                continue;
            }

            if (c == ',') {
                tokens.add(new Token(Token.TokenType.COMMA, ","));
                i++;
                continue;
            }

            if (c == '+' || c == '-' || c == '*' || c == '/' || c == '^' || c == '%' || c == '!') {
                // Check if unary +/-
                if (c == '-' || c == '+') {
                    boolean isUnary = false;
                    if (tokens.isEmpty()) {
                        isUnary = true;
                    } else {
                        Token last = tokens.get(tokens.size() - 1);
                        if (last.getType() == Token.TokenType.OPERATOR ||
                            last.getType() == Token.TokenType.LEFT_PAREN ||
                            last.getType() == Token.TokenType.COMMA) {
                            isUnary = true;
                        }
                    }
                    if (isUnary) {
                        tokens.add(new Token(Token.TokenType.OPERATOR, c == '-' ? "u-" : "u+"));
                        i++;
                        continue;
                    }
                }

                tokens.add(new Token(Token.TokenType.OPERATOR, String.valueOf(c)));
                i++;
                continue;
            }

            throw new IllegalArgumentException("Unexpected character: '" + c + "'");
        }

        return tokens;
    }

    private int getPrecedence(String op) {
        switch (op) {
            case "!":
                return 5;
            case "u-":
            case "u+":
                return 4;
            case "^":
                return 3;
            case "*":
            case "/":
            case "%":
                return 2;
            case "+":
            case "-":
                return 1;
            default:
                return 0;
        }
    }

    private boolean isRightAssociative(String op) {
        return op.equals("^") || op.equals("u-") || op.equals("u+");
    }

    private List<Token> toRpn(List<Token> tokens) {
        List<Token> output = new ArrayList<>();
        Stack<Token> opStack = new Stack<>();

        for (Token token : tokens) {
            switch (token.getType()) {
                case NUMBER:
                    output.add(token);
                    break;
                case FUNCTION:
                    opStack.push(token);
                    break;
                case COMMA:
                    while (!opStack.isEmpty() && opStack.peek().getType() != Token.TokenType.LEFT_PAREN) {
                        output.add(opStack.pop());
                    }
                    if (opStack.isEmpty()) {
                        throw new IllegalArgumentException("Comma misplaced or missing parenthesis");
                    }
                    break;
                case OPERATOR:
                    String o1 = token.getValue();
                    while (!opStack.isEmpty()) {
                        Token top = opStack.peek();
                        if (top.getType() == Token.TokenType.OPERATOR) {
                            String o2 = top.getValue();
                            int p1 = getPrecedence(o1);
                            int p2 = getPrecedence(o2);
                            if ((!isRightAssociative(o1) && p1 <= p2) || (isRightAssociative(o1) && p1 < p2)) {
                                output.add(opStack.pop());
                            } else {
                                break;
                            }
                        } else if (top.getType() == Token.TokenType.FUNCTION) {
                            output.add(opStack.pop());
                        } else {
                            break;
                        }
                    }
                    opStack.push(token);
                    break;
                case LEFT_PAREN:
                    opStack.push(token);
                    break;
                case RIGHT_PAREN:
                    boolean matchedParen = false;
                    while (!opStack.isEmpty()) {
                        Token top = opStack.pop();
                        if (top.getType() == Token.TokenType.LEFT_PAREN) {
                            matchedParen = true;
                            break;
                        } else {
                            output.add(top);
                        }
                    }
                    if (!matchedParen) {
                        throw new IllegalArgumentException("Mismatched parentheses: missing '('");
                    }
                    if (!opStack.isEmpty() && opStack.peek().getType() == Token.TokenType.FUNCTION) {
                        output.add(opStack.pop());
                    }
                    break;
            }
        }

        while (!opStack.isEmpty()) {
            Token top = opStack.pop();
            if (top.getType() == Token.TokenType.LEFT_PAREN || top.getType() == Token.TokenType.RIGHT_PAREN) {
                throw new IllegalArgumentException("Mismatched parentheses");
            }
            output.add(top);
        }

        return output;
    }

    private double evaluateRpn(List<Token> rpn) {
        Stack<Double> stack = new Stack<>();

        for (Token token : rpn) {
            if (token.getType() == Token.TokenType.NUMBER) {
                stack.push(Double.parseDouble(token.getValue()));
            } else if (token.getType() == Token.TokenType.OPERATOR) {
                String op = token.getValue();
                if (op.equals("u-")) {
                    if (stack.isEmpty()) throw new IllegalArgumentException("Invalid unary minus syntax");
                    stack.push(-stack.pop());
                } else if (op.equals("u+")) {
                    if (stack.isEmpty()) throw new IllegalArgumentException("Invalid unary plus syntax");
                    // do nothing
                } else if (op.equals("!")) {
                    if (stack.isEmpty()) throw new IllegalArgumentException("Missing operand for factorial");
                    stack.push(ScientificMath.factorial(stack.pop()));
                } else {
                    if (stack.size() < 2) {
                        throw new IllegalArgumentException("Insufficient operands for operator: " + op);
                    }
                    double b = stack.pop();
                    double a = stack.pop();
                    stack.push(applyBinaryOp(op, a, b));
                }
            } else if (token.getType() == Token.TokenType.FUNCTION) {
                String func = token.getValue();
                if (stack.isEmpty()) {
                    throw new IllegalArgumentException("Missing argument for function: " + func);
                }
                double arg = stack.pop();
                stack.push(applyFunction(func, arg));
            }
        }

        if (stack.size() != 1) {
            throw new IllegalArgumentException("Invalid expression structure");
        }

        return stack.pop();
    }

    private double applyBinaryOp(String op, double a, double b) {
        switch (op) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "*":
                return a * b;
            case "/":
                if (b == 0.0) {
                    throw new ArithmeticException("Cannot divide by zero");
                }
                return a / b;
            case "%":
                if (b == 0.0) {
                    throw new ArithmeticException("Cannot modulo by zero");
                }
                return a % b;
            case "^":
                return Math.pow(a, b);
            default:
                throw new IllegalArgumentException("Unknown operator: " + op);
        }
    }

    private double applyFunction(String func, double val) {
        switch (func) {
            case "sin":
                return ScientificMath.sin(val, isDegrees);
            case "cos":
                return ScientificMath.cos(val, isDegrees);
            case "tan":
                return ScientificMath.tan(val, isDegrees);
            case "asin":
                return ScientificMath.asin(val, isDegrees);
            case "acos":
                return ScientificMath.acos(val, isDegrees);
            case "atan":
                return ScientificMath.atan(val, isDegrees);
            case "sinh":
                return Math.sinh(val);
            case "cosh":
                return Math.cosh(val);
            case "tanh":
                return Math.tanh(val);
            case "log":
                return ScientificMath.log10(val);
            case "ln":
                return ScientificMath.ln(val);
            case "log2":
                return ScientificMath.log2(val);
            case "sqrt":
                return ScientificMath.sqrt(val);
            case "cbrt":
                return ScientificMath.cbrt(val);
            case "abs":
                return Math.abs(val);
            case "exp":
                return Math.exp(val);
            case "floor":
                return Math.floor(val);
            case "ceil":
                return Math.ceil(val);
            case "round":
                return (double) Math.round(val);
            case "fact":
                return ScientificMath.factorial(val);
            default:
                throw new IllegalArgumentException("Unknown function: " + func);
        }
    }
}

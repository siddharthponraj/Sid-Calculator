package com.calculator.test;

import com.calculator.engine.ExpressionParser;
import com.calculator.engine.ScientificMath;

public class ParserTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("Starting Mathematical Engine & Expression Parser Tests...\n");

        ExpressionParser degParser = new ExpressionParser(true);
        ExpressionParser radParser = new ExpressionParser(false);

        // 1. Basic Arithmetic & Precedence
        assertAlmostEquals(degParser.evaluate("3 + 5"), 8.0, "3 + 5");
        assertAlmostEquals(degParser.evaluate("10 - 4"), 6.0, "10 - 4");
        assertAlmostEquals(degParser.evaluate("3 + 5 * 2"), 13.0, "Precedence: 3 + 5 * 2");
        assertAlmostEquals(degParser.evaluate("(3 + 5) * 2"), 16.0, "Parentheses: (3 + 5) * 2");
        assertAlmostEquals(degParser.evaluate("100 / 4 / 5"), 5.0, "Left associativity: 100 / 4 / 5");
        assertAlmostEquals(degParser.evaluate("2 ^ 3 ^ 2"), 512.0, "Right associativity: 2 ^ 3 ^ 2");

        // 2. Unary & Floating point
        assertAlmostEquals(degParser.evaluate("-5 + 10"), 5.0, "Unary minus: -5 + 10");
        assertAlmostEquals(degParser.evaluate("-(3 + 4)"), -7.0, "Unary minus with paren: -(3 + 4)");
        assertAlmostEquals(degParser.evaluate("0.1 + 0.2"), 0.3, "Floating precision: 0.1 + 0.2");

        // 3. Implicit Multiplication
        assertAlmostEquals(degParser.evaluate("2(3 + 4)"), 14.0, "Implicit multiplication: 2(3 + 4)");
        assertAlmostEquals(degParser.evaluate("(2 + 3)(4 + 1)"), 25.0, "Implicit multiplication: (2+3)(4+1)");
        assertAlmostEquals(degParser.evaluate("2pi"), 2 * Math.PI, "Implicit constant: 2pi");

        // 4. Scientific Functions (Degrees)
        assertAlmostEquals(degParser.evaluate("sin(30)"), 0.5, "sin(30 deg)");
        assertAlmostEquals(degParser.evaluate("cos(60)"), 0.5, "cos(60 deg)");
        assertAlmostEquals(degParser.evaluate("tan(45)"), 1.0, "tan(45 deg)");
        assertAlmostEquals(degParser.evaluate("sqrt(144)"), 12.0, "sqrt(144)");
        assertAlmostEquals(degParser.evaluate("cbrt(27)"), 3.0, "cbrt(27)");
        assertAlmostEquals(degParser.evaluate("log(1000)"), 3.0, "log10(1000)");
        assertAlmostEquals(degParser.evaluate("ln(e)"), 1.0, "ln(e)");
        assertAlmostEquals(degParser.evaluate("abs(-42)"), 42.0, "abs(-42)");
        assertAlmostEquals(degParser.evaluate("5!"), 120.0, "Factorial: 5!");

        // 5. Scientific Functions (Radians)
        assertAlmostEquals(radParser.evaluate("sin(pi / 2)"), 1.0, "sin(pi/2 rad)");
        assertAlmostEquals(radParser.evaluate("cos(pi)"), -1.0, "cos(pi rad)");

        // 6. Formatting Checks
        assertEqualString(ScientificMath.formatResult(0.30000000000000004), "0.3", "Format clean precision");
        assertEqualString(ScientificMath.formatResult(120.0), "120", "Format integer strip zero");
        assertEqualString(ScientificMath.formatResult(1e15), "1E15", "Format large scientific");

        // 7. Error Handling Checks
        assertThrows(() -> degParser.evaluate("10 / 0"), "Divide by zero check");
        assertThrows(() -> degParser.evaluate("sqrt(-4)"), "Square root of negative check");
        assertThrows(() -> degParser.evaluate("((3 + 2)"), "Mismatched parentheses check");

        System.out.println(String.format("\n=========================================="));
        System.out.println(String.format("Tests Summary: Passed = %d, Failed = %d", passed, failed));
        System.out.println(String.format("=========================================="));

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void assertAlmostEquals(double actual, double expected, String testName) {
        if (Math.abs(actual - expected) < 1e-9) {
            System.out.println("[PASS] " + testName + " = " + actual);
            passed++;
        } else {
            System.err.println("[FAIL] " + testName + " -> Expected: " + expected + ", Got: " + actual);
            failed++;
        }
    }

    private static void assertEqualString(String actual, String expected, String testName) {
        if (actual.equals(expected)) {
            System.out.println("[PASS] " + testName + " = " + actual);
            passed++;
        } else {
            System.err.println("[FAIL] " + testName + " -> Expected: " + expected + ", Got: " + actual);
            failed++;
        }
    }

    private static void assertThrows(Runnable runnable, String testName) {
        try {
            runnable.run();
            System.err.println("[FAIL] " + testName + " -> Expected Exception was not thrown!");
            failed++;
        } catch (Exception e) {
            System.out.println("[PASS] " + testName + " (Threw expected " + e.getClass().getSimpleName() + ": " + e.getMessage() + ")");
            passed++;
        }
    }
}

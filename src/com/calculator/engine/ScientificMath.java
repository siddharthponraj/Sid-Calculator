package com.calculator.engine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class ScientificMath {

    public static final double PI = Math.PI;
    public static final double E = Math.E;
    public static final double PHI = 1.618033988749895;

    public static double factorial(double n) {
        if (n < 0) {
            throw new ArithmeticException("Factorial is undefined for negative numbers");
        }
        if (n != Math.floor(n)) {
            // Gamma function approximation for fractional values
            return gamma(n + 1);
        }
        if (n > 170) {
            throw new ArithmeticException("Result overflow for factorial (>170!)");
        }
        double result = 1.0;
        int intN = (int) n;
        for (int i = 2; i <= intN; i++) {
            result *= i;
        }
        return result;
    }

    private static double gamma(double x) {
        // Lanczos approximation
        double[] p = {
            676.5203681218851,
            -1259.139216722289,
            771.32342877765313,
            -176.61502916214059,
            12.507343278686905,
            -0.13857109583115912,
            9.9843695780195716e-6,
            1.5056327351493116e-7
        };
        int g = 7;
        if (x < 0.5) {
            return Math.PI / (Math.sin(Math.PI * x) * gamma(1 - x));
        }
        x -= 1;
        double a = 0.99999999999980993;
        for (int i = 0; i < p.length; i++) {
            a += p[i] / (x + i + 1);
        }
        double t = x + g + 0.5;
        return Math.sqrt(2 * Math.PI) * Math.pow(t, x + 0.5) * Math.exp(-t) * a;
    }

    public static double sin(double val, boolean isDegrees) {
        if (isDegrees) {
            val = Math.toRadians(val);
        }
        double res = Math.sin(val);
        return cleanNearZero(res);
    }

    public static double cos(double val, boolean isDegrees) {
        if (isDegrees) {
            val = Math.toRadians(val);
        }
        double res = Math.cos(val);
        return cleanNearZero(res);
    }

    public static double tan(double val, boolean isDegrees) {
        if (isDegrees) {
            double normalized = Math.abs(val % 180);
            if (Math.abs(normalized - 90) < 1e-9) {
                throw new ArithmeticException("Tangent undefined at 90°");
            }
            val = Math.toRadians(val);
        }
        double res = Math.tan(val);
        return cleanNearZero(res);
    }

    public static double asin(double val, boolean isDegrees) {
        if (val < -1.0 || val > 1.0) {
            throw new ArithmeticException("asin input out of range [-1, 1]");
        }
        double rad = Math.asin(val);
        return isDegrees ? Math.toDegrees(rad) : rad;
    }

    public static double acos(double val, boolean isDegrees) {
        if (val < -1.0 || val > 1.0) {
            throw new ArithmeticException("acos input out of range [-1, 1]");
        }
        double rad = Math.acos(val);
        return isDegrees ? Math.toDegrees(rad) : rad;
    }

    public static double atan(double val, boolean isDegrees) {
        double rad = Math.atan(val);
        return isDegrees ? Math.toDegrees(rad) : rad;
    }

    public static double log10(double val) {
        if (val <= 0) {
            throw new ArithmeticException("log10 undefined for non-positive values");
        }
        return Math.log10(val);
    }

    public static double ln(double val) {
        if (val <= 0) {
            throw new ArithmeticException("ln undefined for non-positive values");
        }
        return Math.log(val);
    }

    public static double log2(double val) {
        if (val <= 0) {
            throw new ArithmeticException("log2 undefined for non-positive values");
        }
        return Math.log(val) / Math.log(2.0);
    }

    public static double sqrt(double val) {
        if (val < 0) {
            throw new ArithmeticException("Square root of negative number is complex");
        }
        return Math.sqrt(val);
    }

    public static double cbrt(double val) {
        return Math.cbrt(val);
    }

    public static double cleanNearZero(double val) {
        if (Math.abs(val) < 1e-15) {
            return 0.0;
        }
        if (Math.abs(val - Math.round(val)) < 1e-14) {
            return Math.round(val);
        }
        return val;
    }

    public static String formatResult(double value) {
        if (Double.isNaN(value)) {
            return "NaN";
        }
        if (Double.isInfinite(value)) {
            return value > 0 ? "Infinity" : "-Infinity";
        }

        value = cleanNearZero(value);

        // Check if value is very large or very small (use scientific notation)
        double absVal = Math.abs(value);
        if ((absVal >= 1e12 || (absVal < 1e-6 && absVal > 0))) {
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
            DecimalFormat sciFormat = new DecimalFormat("0.######E0", symbols);
            return sciFormat.format(value);
        }

        try {
            BigDecimal bd = BigDecimal.valueOf(value);
            // Strip trailing zeros if integer or clean decimal
            bd = bd.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros();
            return bd.toPlainString();
        } catch (Exception e) {
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
            DecimalFormat df = new DecimalFormat("#,##0.##########", symbols);
            return df.format(value);
        }
    }
}

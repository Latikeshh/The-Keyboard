package com.laki.keyboard.calci;

import com.laki.keyboard.base.BaseLakiComponent;
import java.util.Locale;

/**
 * Smart equation solver for linear and quadratic equations.
 * Supports implicit multiplication (e.g., 2x) and various formats.
 */
public class EquationSolver extends BaseLakiComponent {
    private static final EquationSolver logger = new EquationSolver();

    public static String solve(String equation) {
        if (equation == null || !equation.contains("=")) return null;

        try {
            String cleaned = equation.replace(" ", "").replace("x", "*x").replace("X", "*x");
            // Fix double asterisks from previous replace if user already had *
            cleaned = cleaned.replace("**", "*");
            // Fix cases like -*x or +*x
            cleaned = cleaned.replace("-*x", "-x").replace("+*x", "+x").replace("(*x", "(x").replace("=*", "=");
            // Handle cases where x is at the start
            if (cleaned.startsWith("*x")) cleaned = cleaned.substring(1);
            
            String[] sides = cleaned.split("=");
            if (sides.length != 2) return null;

            // For now, let's handle simple linear: ax + b = c  => x = (c-b)/a
            // and quadratic: ax^2 + bx + c = 0
            
            // Move everything to the left side: exprL - (exprR) = 0
            String unified = "(" + sides[0] + ")-(" + sides[1] + ")";
            
            // We can use Newton's method or a similar numerical approach for "smart" solving of complex equations
            // or simplify to a polynomial form for common ones.
            
            // Let's try to find roots using a simple numerical search if it's not obviously linear/quadratic
            return solveNumerically(unified);

        } catch (Exception e) {
            return null;
        }
    }

    private static String solveNumerically(String expression) {
        if (!expression.contains("x")) return null;

        java.util.List<Double> roots = new java.util.ArrayList<>();
        double[] startingPoints = {0, 1, -1, 10, -10, 5, -5, 2, -2, 0.5, -0.5, 100, -100};
        
        for (double start : startingPoints) {
            double x = start;
            for (int i = 0; i < 80; i++) {
                double fx = evaluateWithX(expression, x);
                if (Double.isNaN(fx) || Double.isInfinite(fx)) break;
                
                if (Math.abs(fx) < 1e-10) {
                    addUniqueRoot(roots, x);
                    break;
                }
                
                double dfx = (evaluateWithX(expression, x + 1e-7) - fx) / 1e-7;
                if (Math.abs(dfx) < 1e-12) break;
                
                double nextX = x - fx / dfx;
                if (Double.isNaN(nextX) || Double.isInfinite(nextX)) break;
                if (Math.abs(nextX - x) < 1e-11) {
                    addUniqueRoot(roots, nextX);
                    break;
                }
                x = nextX;
            }
        }
        
        if (roots.isEmpty()) return null;
        
        java.util.Collections.sort(roots);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < roots.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(formatResult(roots.get(i)));
        }
        return sb.toString();
    }

    private static void addUniqueRoot(java.util.List<Double> roots, double x) {
        for (double r : roots) {
            if (Math.abs(r - x) < 1e-4) return;
        }
        roots.add(x);
    }

    private static double evaluateWithX(String expression, double xValue) {
        String substituted = expression.replace("x", "(" + xValue + ")");
        try {
            return CalculatorEvaluator.eval(substituted);
        } catch (Exception e) {
            return Double.NaN;
        }
    }

    private static String formatResult(double x) {
        String res;
        if (Math.abs(x - Math.round(x)) < 1e-9) {
            res = String.valueOf((long) Math.round(x));
        } else {
            res = String.format(Locale.US, "%.6g", x);
            if (res.contains(".")) {
                res = res.replaceFirst("0+$", "").replaceFirst("\\.$", "");
            }
        }
        return "x=" + res;
    }
}

package com.laki.keyboard.calci;

import com.laki.keyboard.base.BaseLakiComponent;

import java.util.Locale;

/**
 * A simple mathematical expression evaluator supporting basic arithmetic,
 * parentheses, trigonometric functions, unit conversions, and more constants.
 */
public class CalculatorEvaluator extends BaseLakiComponent {
    private static final CalculatorEvaluator logger = new CalculatorEvaluator();

    public static String evaluate(String expression) {
        if (expression == null || expression.isEmpty()) return null;

        try {
            // Clean and normalize expression
            String cleaned = expression.trim();
            // Support 'x' as multiplication symbol
            cleaned = cleaned.replace("x", "*");
            cleaned = cleaned.replace("X", "*");

            String targetUnit = null;

            // Handle unit conversion: "VALUE UNIT1 to UNIT2" or "VALUE UNIT1 in UNIT2"
            String lower = cleaned.toLowerCase();
            int toIndex = lower.lastIndexOf(" to ");
            if (toIndex == -1) toIndex = lower.lastIndexOf(" in ");
            
            if (toIndex != -1) {
                String possibleUnit = lower.substring(toIndex + 4).trim();
                if (isUnit(possibleUnit)) {
                    targetUnit = possibleUnit;
                    cleaned = cleaned.substring(0, toIndex).trim();
                }
            }

            // Basic validation: must contain at least one operator, a known function, or a unit conversion
            boolean hasOperator = cleaned.matches(".*[+\\-\\*/\\^\\(\\)].*");
            boolean hasFunction = cleaned.matches(".*\\b(?i)(sin|cos|tan|sqrt|log|ln|abs|ceil|floor|round)\\b.*");
            boolean hasConstant = cleaned.matches(".*\\b(?i)(pi|e)\\b.*");
            boolean hasDigit = cleaned.matches(".*[0-9].*");
            boolean hasUnit = (cleaned.matches(".*[0-9]\\s*[a-zA-Z]+\\b.*") && !hasFunction && !hasConstant) || targetUnit != null;

            if (!hasOperator && !hasFunction && !hasUnit && !hasConstant) {
                return null;
            }

            // If it contains an equals sign, try solving it as an equation first
            if (cleaned.contains("=")) {
                String solution = EquationSolver.solve(cleaned);
                if (solution != null) return solution;
            }

            // Must contain at least one digit or a constant like pi/e
            if (!hasDigit && !hasConstant) return null;

            double result = eval(cleaned);
            
            if (targetUnit != null) {
                double multiplier = getUnitMultiplier(targetUnit);
                result /= multiplier;
            }

            if (Double.isInfinite(result) || Double.isNaN(result)) return null;
            
            if (result == (long) result) {
                return String.format(Locale.US, "%d", (long) result);
            } else {
                // Use a reasonable number of significant digits
                String formatted = String.format(Locale.US, "%.8g", result);
                if (formatted.contains(".")) {
                    formatted = formatted.replaceFirst("0+$", "").replaceFirst("\\.$", "");
                }
                return formatted;
            }
        } catch (Exception e) {
            // Only log if it's a real system error, not just a malformed math expression or unknown function
            String msg = e.getMessage();
            boolean isExpectedError = msg != null && (msg.contains("Unexpected") || msg.contains("Unknown function") || msg.contains("Missing ')'"));
            if (!(e instanceof RuntimeException && isExpectedError)) {
                logger.recordError("Evaluating expression: " + expression, e);
            }
            return null;
        }
    }

    private static double getUnitMultiplier(String unit) {
        String n = normalizeUnit(unit);
        switch (n) {
            // Weight (base: gram)
            case "mg": return 0.001;
            case "g": return 1.0;
            case "kg": return 1000.0;
            case "t": return 1000000.0;
            case "lb": return 453.592;
            case "oz": return 28.3495;
            
            // Length (base: meter)
            case "mm": return 0.001;
            case "cm": return 0.01;
            case "m": return 1.0;
            case "km": return 1000.0;
            case "in": return 0.0254;
            case "ft": return 0.3048;
            case "yd": return 0.9144;
            case "mi": return 1609.34;
            
            // Volume (base: liter)
            case "ml": return 0.001;
            case "l": return 1.0;
            case "gal": return 3.78541;
            case "qt": return 0.946353;
            case "pt": return 0.473176;
            case "cup": return 0.24;
            
            // Data (base: byte)
            case "b": return 1.0;
            case "kb": return 1024.0;
            case "mb": return 1024.0 * 1024;
            case "gb": return 1024.0 * 1024 * 1024;
            case "tb": return 1024.0 * 1024 * 1024 * 1024;

            // Time (base: second)
            case "ms": return 0.001;
            case "s": return 1.0;
            case "min": return 60.0;
            case "h": return 3600.0;
            case "day": return 86400.0;
            
            default: return 1.0;
        }
    }

    private static String normalizeUnit(String unit) {
        unit = unit.toLowerCase();
        // Remove plural 's' if it's a longer word
        if (unit.endsWith("s") && unit.length() > 3) unit = unit.substring(0, unit.length() - 1);
        
        switch (unit) {
            case "milligram": return "mg";
            case "gram": return "g";
            case "kilogram": return "kg";
            case "ton": return "t";
            case "pound": return "lb";
            case "ounce": return "oz";
            case "millimeter": return "mm";
            case "centimeter": return "cm";
            case "meter": return "m";
            case "kilometer": return "km";
            case "inch": return "in";
            case "foot": case "feet": return "ft";
            case "yard": return "yd";
            case "mile": return "mi";
            case "milliliter": return "ml";
            case "liter": return "l";
            case "gallon": return "gal";
            case "quart": return "qt";
            case "pint": return "pt";
            case "byte": return "b";
            case "kilobyte": return "kb";
            case "megabyte": return "mb";
            case "gigabyte": return "gb";
            case "terabyte": return "tb";
            case "millisecond": return "ms";
            case "second": return "s";
            case "minute": return "min";
            case "hour": return "h";
            default: return unit;
        }
    }

    private static boolean isUnit(String unit) {
        String n = normalizeUnit(unit);
        switch (n) {
            case "mg": case "g": case "kg": case "t": case "lb": case "oz":
            case "mm": case "cm": case "m": case "km": case "in": case "ft": case "yd": case "mi":
            case "ml": case "l": case "gal": case "qt": case "pt": case "cup":
            case "b": case "kb": case "mb": case "gb": case "tb":
            case "ms": case "s": case "min": case "h": case "day":
                return true;
            default:
                return false;
        }
    }

    public static double eval(final String str) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < str.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if      (eat('+')) x += parseTerm(); // addition
                    else if (eat('-')) x -= parseTerm(); // subtraction
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if      (eat('*')) x *= parseFactor(); // multiplication
                    else if (eat('/')) x /= parseFactor(); // division
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return +parseFactor(); // unary plus
                if (eat('-')) return -parseFactor(); // unary minus

                double x;
                int startPos = this.pos;
                if (eat('(')) { // parentheses
                    x = parseExpression();
                    if (!eat(')')) throw new RuntimeException("Missing ')'");
                } else if ((ch >= '0' && ch <= '9') || ch == '.') { // numbers
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                    
                    // Check for unit suffix immediately after number
                    int unitStart = this.pos;
                    while (ch == ' ') nextChar();
                    int letterStart = this.pos;
                    while ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z')) nextChar();
                    if (this.pos > letterStart) {
                        String unit = str.substring(letterStart, this.pos);
                        if (isUnit(unit)) {
                            x *= getUnitMultiplier(unit);
                        } else {
                            // Backtrack if not a recognized unit
                            this.pos = unitStart;
                            ch = unitStart < str.length() ? str.charAt(unitStart) : -1;
                        }
                    } else {
                        this.pos = unitStart;
                        ch = unitStart < str.length() ? str.charAt(unitStart) : -1;
                    }
                } else if (ch >= 'a' && ch <= 'z') { // functions and constants
                    while (ch >= 'a' && ch <= 'z') nextChar();
                    String func = str.substring(startPos, this.pos);
                    
                    if (func.equals("pi")) {
                        x = Math.PI;
                    } else if (func.equals("e")) {
                        x = Math.E;
                    } else {
                        if (eat('(')) {
                            x = parseExpression();
                            if (!eat(')')) throw new RuntimeException("Missing ')'");
                        } else {
                            x = parseFactor();
                        }
                        if (func.equals("sqrt")) x = Math.sqrt(x);
                        else if (func.equals("sin")) x = Math.sin(Math.toRadians(x));
                        else if (func.equals("cos")) x = Math.cos(Math.toRadians(x));
                        else if (func.equals("tan")) x = Math.tan(Math.toRadians(x));
                        else if (func.equals("log")) x = Math.log10(x);
                        else if (func.equals("ln")) x = Math.log(x);
                        else if (func.equals("abs")) x = Math.abs(x);
                        else if (func.equals("ceil")) x = Math.ceil(x);
                        else if (func.equals("floor")) x = Math.floor(x);
                        else if (func.equals("round")) x = Math.round(x);
                        else throw new RuntimeException("Unknown function: " + func);
                    }
                } else {
                    throw new RuntimeException("Unexpected: " + (char) ch);
                }

                if (eat('^')) x = Math.pow(x, parseFactor()); // exponentiation

                return x;
            }
        }.parse();
    }
}


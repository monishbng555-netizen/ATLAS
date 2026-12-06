import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Calculator provides safe arithmetic evaluation for the ATLAS server.
 * Supports addition (+), subtraction (-), multiplication (*), and division (/)
 * without executing any external scripts or arbitrary code.
 */
public class Calculator {

    // Matches: <number1> <operator> <number2>, supporting optional signs and decimals.
    private static final Pattern EXPRESSION_PATTERN = Pattern.compile(
            "^\\s*([+-]?\\d+(?:\\.\\d+)?)\\s*([+\\-*/])\\s*([+-]?\\d+(?:\\.\\d+)?)\\s*$"
    );

    /**
     * Evaluates a simple binary arithmetic expression such as "100 + 200".
     *
     * @param expression the expression string after the "calculate" keyword
     * @return formatted result string or a user-friendly error message
     */
    public String evaluate(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return "Error: Missing expression. Example: calculate 100 + 200";
        }

        Matcher matcher = EXPRESSION_PATTERN.matcher(expression);
        if (!matcher.matches()) {
            return "Error: Invalid expression. Use format: calculate <num1> <+|-|*|/> <num2> (e.g., calculate 100 + 200)";
        }

        try {
            double num1 = Double.parseDouble(matcher.group(1));
            String operator = matcher.group(2);
            double num2 = Double.parseDouble(matcher.group(3));

            double result;
            switch (operator) {
                case "+":
                    result = num1 + num2;
                    break;
                case "-":
                    result = num1 - num2;
                    break;
                case "*":
                    result = num1 * num2;
                    break;
                case "/":
                    if (num2 == 0.0) {
                        return "Error: Division by zero is not allowed.";
                    }
                    result = num1 / num2;
                    break;
                default:
                    return "Error: Unsupported operator '" + operator + "'. Use +, -, *, or /.";
            }

            if (Double.isNaN(result) || Double.isInfinite(result)) {
                return "Error: Calculation result is out of range.";
            }

            return "Result = " + formatNumber(result);
        } catch (NumberFormatException e) {
            return "Error: Invalid number in expression.";
        }
    }

    /**
     * Formats floating-point results cleanly (e.g., 300.0 -> "300", 2.500 -> "2.5").
     */
    private String formatNumber(double value) {
        if (value == Math.rint(value) && Math.abs(value) <= Long.MAX_VALUE) {
            return String.valueOf((long) value);
        }
        BigDecimal bd = BigDecimal.valueOf(value).setScale(6, RoundingMode.HALF_UP).stripTrailingZeros();
        return bd.toPlainString();
    }
}

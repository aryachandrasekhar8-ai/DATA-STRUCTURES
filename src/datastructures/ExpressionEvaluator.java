package datastructures;

/**
 * Expression handler implementing Stack-based algorithms:
 * 1. Balanced delimiter check (parentheses, braces, brackets)
 * 2. Infix to Postfix conversion (Shunting-yard algorithm using CustomStack)
 * 3. Postfix evaluation (using CustomStack) for dynamic fine surcharge formulas.
 * Satisfies Phase 1 requirement: "Applying stack for simple expression handling".
 */
public class ExpressionEvaluator {

    public static class EvaluationResult {
        public boolean valid;
        public String error;
        public String infix;
        public String postfix;
        public double result;
        public String[] steps;

        public String toJson() {
            StringBuilder sb = new StringBuilder("{");
            sb.append("\"valid\":").append(valid).append(",");
            sb.append("\"error\":").append(error == null ? "null" : "\"" + escape(error) + "\"").append(",");
            sb.append("\"infix\":\"").append(escape(infix)).append("\",");
            sb.append("\"postfix\":\"").append(escape(postfix)).append("\",");
            sb.append("\"result\":").append(result).append(",");
            sb.append("\"steps\":[");
            if (steps != null) {
                for (int i = 0; i < steps.length; i++) {
                    if (i > 0) sb.append(",");
                    sb.append("\"").append(escape(steps[i])).append("\"");
                }
            }
            sb.append("]}");
            return sb.toString();
        }

        private static String escape(String s) {
            if (s == null) return "";
            return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", "");
        }
    }

    /**
     * Checks if brackets in expression are balanced.
     */
    public static boolean isBalanced(String expr) {
        CustomStack<Character> stack = new CustomStack<>();
        for (int i = 0; i < expr.length(); i++) {
            char ch = expr.charAt(i);
            if (ch == '(' || ch == '{' || ch == '[') {
                stack.push(ch);
            } else if (ch == ')' || ch == '}' || ch == ']') {
                if (stack.isEmpty()) return false;
                char top = stack.pop();
                if ((ch == ')' && top != '(') ||
                    (ch == '}' && top != '{') ||
                    (ch == ']' && top != '[')) {
                    return false;
                }
            }
        }
        return stack.isEmpty();
    }

    private static int precedence(char op) {
        switch (op) {
            case '+':
            case '-':
                return 1;
            case '*':
            case '/':
            case '%':
                return 2;
            case '^':
                return 3;
            default:
                return -1;
        }
    }

    /**
     * Converts Infix expression to Postfix using CustomStack.
     */
    public static String infixToPostfix(String expr) {
        StringBuilder result = new StringBuilder();
        CustomStack<Character> stack = new CustomStack<>();

        int i = 0;
        int n = expr.length();

        while (i < n) {
            char ch = expr.charAt(i);

            if (Character.isWhitespace(ch)) {
                i++;
                continue;
            }

            // If operand (number or decimal)
            if (Character.isDigit(ch) || ch == '.') {
                StringBuilder num = new StringBuilder();
                while (i < n && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    num.append(expr.charAt(i));
                    i++;
                }
                result.append(num).append(" ");
                continue;
            } else if (ch == '(' || ch == '{' || ch == '[') {
                stack.push(ch);
            } else if (ch == ')' || ch == '}' || ch == ']') {
                char expectedOpen = (ch == ')') ? '(' : (ch == '}' ? '{' : '[');
                while (!stack.isEmpty() && stack.peek() != expectedOpen) {
                    result.append(stack.pop()).append(" ");
                }
                if (!stack.isEmpty()) {
                    stack.pop(); // remove matching open bracket
                }
            } else if (ch == '+' || ch == '-' || ch == '*' || ch == '/' || ch == '^') {
                while (!stack.isEmpty() && precedence(ch) <= precedence(stack.peek())) {
                    result.append(stack.pop()).append(" ");
                }
                stack.push(ch);
            }
            i++;
        }

        while (!stack.isEmpty()) {
            char op = stack.pop();
            if (op != '(' && op != ')' && op != '{' && op != '}' && op != '[' && op != ']') {
                result.append(op).append(" ");
            }
        }

        return result.toString().trim();
    }

    /**
     * Evaluates postfix expression using CustomStack.
     */
    public static double evaluatePostfix(String postfix) {
        CustomStack<Double> stack = new CustomStack<>();
        String[] tokens = postfix.split("\\s+");

        for (String token : tokens) {
            if (token.isEmpty()) continue;
            if (token.length() == 1 && "+-*/^".contains(token)) {
                if (stack.size() < 2) {
                    throw new IllegalArgumentException("Invalid postfix expression: not enough operands");
                }
                double b = stack.pop();
                double a = stack.pop();
                double res = 0;
                switch (token.charAt(0)) {
                    case '+': res = a + b; break;
                    case '-': res = a - b; break;
                    case '*': res = a * b; break;
                    case '/': 
                        if (b == 0) throw new ArithmeticException("Division by zero");
                        res = a / b; 
                        break;
                    case '^': res = Math.pow(a, b); break;
                }
                stack.push(res);
            } else {
                try {
                    stack.push(Double.parseDouble(token));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Unknown token: " + token);
                }
            }
        }

        if (stack.size() != 1) {
            throw new IllegalArgumentException("Invalid postfix evaluation result");
        }
        return stack.pop();
    }

    /**
     * Complete evaluation with steps
     */
    public static EvaluationResult process(String expr) {
        EvaluationResult res = new EvaluationResult();
        res.infix = expr;

        if (expr == null || expr.trim().isEmpty()) {
            res.valid = false;
            res.error = "Expression is empty";
            return res;
        }

        if (!isBalanced(expr)) {
            res.valid = false;
            res.error = "Unbalanced parentheses / brackets";
            return res;
        }

        try {
            res.postfix = infixToPostfix(expr);
            res.result = evaluatePostfix(res.postfix);
            res.valid = true;
            res.steps = new String[] {
                "Step 1: Parentheses validation passed (CharStack checked)",
                "Step 2: Shunting-yard conversion to Postfix: " + res.postfix,
                "Step 3: CustomStack evaluation evaluated final value: " + String.format("%.2f", res.result)
            };
        } catch (Exception e) {
            res.valid = false;
            res.error = e.getMessage();
        }
        return res;
    }
}

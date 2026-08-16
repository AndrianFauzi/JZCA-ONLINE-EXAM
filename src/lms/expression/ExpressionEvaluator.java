package lms.expression;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;

/**
 * Modul 2: Auto-Grading Expression Evaluation.
 *
 * infixToPostfix(): algoritma Shunting-Yard, iteratif dengan Deque<String>
 * evaluatePostfix(): evaluasi postfix, iteratif dengan Deque<Double>
 *
 * Sengaja dibuat ITERATIF (bukan rekursif) agar tidak bergantung pada JVM
 * call stack yang berukuran tetap dan kecil -- inilah penyebab StackOverflowError
 * pada sistem lama untuk ekspresi yang panjang/deeply nested. Deque di sini
 * dialokasikan di heap, yang jauh lebih besar dan predictable.
 */
public class ExpressionEvaluator {

    private static final Map<String, Integer> PRECEDENCE = Map.of(
            "+", 1, "-", 1, "*", 2, "/", 2, "^", 3
    );

    private static boolean isOperator(String token) {
        return PRECEDENCE.containsKey(token);
    }

    private static boolean isRightAssociative(String token) {
        return token.equals("^");
    }

    private static List<String> tokenize(String expr) {
        List<String> tokens = new ArrayList<>();
        int i = 0, n = expr.length();
        while (i < n) {
            char c = expr.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (Character.isLetterOrDigit(c)) {
                StringBuilder sb = new StringBuilder();
                while (i < n && (Character.isLetterOrDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    sb.append(expr.charAt(i));
                    i++;
                }
                tokens.add(sb.toString());
            } else if (c == '(' || c == ')' || isOperator(String.valueOf(c))) {
                tokens.add(String.valueOf(c));
                i++;
            } else {
                throw new IllegalArgumentException("Karakter tidak valid: " + c);
            }
        }
        return tokens;
    }

    public String infixToPostfix(String expr) {
        List<String> tokens = tokenize(expr);
        Deque<String> operatorStack = new ArrayDeque<>();
        StringBuilder output = new StringBuilder();

        for (String token : tokens) {
            if (token.equals("(")) {
                operatorStack.push(token);
            } else if (token.equals(")")) {
                while (!operatorStack.isEmpty() && !operatorStack.peek().equals("(")) {
                    output.append(operatorStack.pop()).append(' ');
                }
                if (operatorStack.isEmpty()) throw new IllegalArgumentException("Kurung tidak seimbang");
                operatorStack.pop();
            } else if (isOperator(token)) {
                while (!operatorStack.isEmpty() && isOperator(operatorStack.peek()) &&
                        (PRECEDENCE.get(operatorStack.peek()) > PRECEDENCE.get(token) ||
                                (PRECEDENCE.get(operatorStack.peek()).equals(PRECEDENCE.get(token))
                                        && !isRightAssociative(token)))) {
                    output.append(operatorStack.pop()).append(' ');
                }
                operatorStack.push(token);
            } else {
                output.append(token).append(' ');
            }
        }
        while (!operatorStack.isEmpty()) {
            String op = operatorStack.pop();
            if (op.equals("(")) throw new IllegalArgumentException("Kurung tidak seimbang");
            output.append(op).append(' ');
        }
        return output.toString().trim();
    }

    public double evaluatePostfix(String postfix, Map<String, Double> variableValues) {
        Deque<Double> operandStack = new ArrayDeque<>();
        for (String token : postfix.split("\\s+")) {
            if (token.isEmpty()) continue;
            if (isOperator(token)) {
                if (operandStack.size() < 2) throw new IllegalArgumentException("Ekspresi tidak valid");
                double b = operandStack.pop();
                double a = operandStack.pop();
                operandStack.push(applyOperator(a, b, token));
            } else {
                double value = variableValues.containsKey(token)
                        ? variableValues.get(token) : Double.parseDouble(token);
                operandStack.push(value);
            }
        }
        if (operandStack.size() != 1) throw new IllegalArgumentException("Ekspresi tidak valid");
        return operandStack.pop();
    }

    private double applyOperator(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/":
                if (b == 0) throw new ArithmeticException("Pembagian dengan nol");
                return a / b;
            case "^": return Math.pow(a, b);
            default: throw new IllegalArgumentException("Operator tidak dikenal: " + op);
        }
    }
}

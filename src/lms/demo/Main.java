package lms.demo;

import lms.expression.ExpressionEvaluator;
import lms.submission.Submission;
import lms.submission.SubmissionEngine;

import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        demoSubmissionEngine();
        System.out.println();
        demoExpressionEvaluator();
        System.out.println();
        demoLongNestedExpressionNoStackOverflow();
    }

    private static void demoSubmissionEngine() {
        System.out.println("=== Modul 1: Assignment Submission Engine ===");
        SubmissionEngine engine = new SubmissionEngine();

        engine.addSubmission(new Submission("S1", "student-A", "A01", "answerA1.pdf"));
        engine.addSubmission(new Submission("S2", "student-B", "A01", "answerB1.pdf"));
        engine.addSubmission(new Submission("S3", "student-A", "A01", "answerA2-fixed.pdf"));

        System.out.println("Search by ID (S2): " + engine.searchSubmission("S2"));

        boolean undone = engine.undoSubmission("student-B");
        System.out.println("Undo submission terakhir student-B: " + undone);

        System.out.println("Pending sebelum diproses: " + engine.pendingCount());

        Submission processed;
        while ((processed = engine.processSubmission()) != null) {
            System.out.println("Diproses (urutan FIFO): " + processed);
        }
        System.out.println("Pending setelah diproses semua: " + engine.pendingCount());
    }

    private static void demoExpressionEvaluator() {
        System.out.println("=== Modul 2: Auto-Grading Expression Evaluation ===");
        ExpressionEvaluator evaluator = new ExpressionEvaluator();

        String infix = "A + B * C";
        String postfix = evaluator.infixToPostfix(infix);
        System.out.println("Infix   : " + infix);
        System.out.println("Postfix : " + postfix);

        Map<String, Double> vars = new HashMap<>();
        vars.put("A", 2.0);
        vars.put("B", 3.0);
        vars.put("C", 4.0);
        double result = evaluator.evaluatePostfix(postfix, vars);
        System.out.println("A=2, B=3, C=4 -> hasil = " + result + " (ekspektasi 14.0)");

        String infix2 = "( A + B ) * ( C - 1 ) ^ 2";
        String postfix2 = evaluator.infixToPostfix(infix2);
        System.out.println("Infix   : " + infix2);
        System.out.println("Postfix : " + postfix2);
        double result2 = evaluator.evaluatePostfix(postfix2, vars);
        System.out.println("Hasil   : " + result2 + " (ekspektasi (2+3)*(4-1)^2 = 45.0)");
    }

    private static void demoLongNestedExpressionNoStackOverflow() {
        System.out.println("=== Uji ekspresi deeply nested (memastikan tidak StackOverflowError) ===");
        int depth = 50_000;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < depth; i++) sb.append("(");
        sb.append("1");
        for (int i = 0; i < depth; i++) sb.append(" + 1)");

        ExpressionEvaluator evaluator = new ExpressionEvaluator();
        long start = System.nanoTime();
        String postfix = evaluator.infixToPostfix(sb.toString());
        double result = evaluator.evaluatePostfix(postfix, Map.of());
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        System.out.println("Depth nesting     : " + depth);
        System.out.println("Hasil evaluasi    : " + result + " (ekspektasi " + (depth + 1) + ".0)");
        System.out.println("Waktu proses      : " + elapsedMs + " ms");
        System.out.println("Tidak terjadi StackOverflowError karena implementasi iteratif berbasis Deque.");
    }
}

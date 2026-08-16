package lms.submission;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Modul 1: Assignment Submission Engine.
 *
 * - Queue (ArrayDeque, FIFO)      -> processing sesuai urutan kedatangan
 * - Stack per-mahasiswa (ArrayDeque, LIFO) -> undo submission terakhir
 * - HashMap<submissionID, Submission>      -> pencarian O(1)
 *
 * Undo dilakukan lewat lazy deletion (soft-delete flag), bukan menghapus dari
 * tengah queue, sehingga tetap O(1) dan tidak mengganggu urutan FIFO.
 */
public class SubmissionEngine {

    private static final long UNDO_WINDOW_MILLIS = 5 * 60 * 1000; // 5 menit

    private final Deque<Submission> processingQueue = new ArrayDeque<>();
    private final Map<String, Submission> submissionIndex = new HashMap<>();
    private final Map<String, Deque<Submission>> studentRecentSubmissions = new HashMap<>();

    public synchronized void addSubmission(Submission submission) {
        processingQueue.addLast(submission);
        submissionIndex.put(submission.getSubmissionID(), submission);
        studentRecentSubmissions
                .computeIfAbsent(submission.getStudentID(), k -> new ArrayDeque<>())
                .push(submission);
    }

    public synchronized boolean undoSubmission(String studentID) {
        Deque<Submission> stack = studentRecentSubmissions.get(studentID);
        if (stack == null || stack.isEmpty()) return false;

        Submission last = stack.peek();
        long elapsed = System.currentTimeMillis() - last.getTimestamp();
        if (elapsed > UNDO_WINDOW_MILLIS) return false;
        if (last.isCancelled()) return false;

        last.cancel();
        stack.pop();
        return true;
    }

    public synchronized Submission processSubmission() {
        while (!processingQueue.isEmpty()) {
            Submission next = processingQueue.pollFirst();
            if (!next.isCancelled()) {
                return next;
            }
        }
        return null;
    }

    public Submission searchSubmission(String submissionID) {
        return submissionIndex.get(submissionID);
    }

    public int pendingCount() {
        return processingQueue.size();
    }
}

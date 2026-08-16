package lms.submission;

import java.util.concurrent.atomic.AtomicBoolean;

public class Submission {
    private final String submissionID;
    private final String studentID;
    private final String assignmentID;
    private final long timestamp;
    private final String answerFile;
    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    public Submission(String submissionID, String studentID, String assignmentID, String answerFile) {
        this.submissionID = submissionID;
        this.studentID = studentID;
        this.assignmentID = assignmentID;
        this.answerFile = answerFile;
        this.timestamp = System.currentTimeMillis();
    }

    public String getSubmissionID() { return submissionID; }
    public String getStudentID() { return studentID; }
    public String getAssignmentID() { return assignmentID; }
    public long getTimestamp() { return timestamp; }
    public String getAnswerFile() { return answerFile; }
    public boolean isCancelled() { return cancelled.get(); }
    public void cancel() { cancelled.set(true); }

    @Override
    public String toString() {
        return "Submission{id=" + submissionID + ", student=" + studentID +
                ", assignment=" + assignmentID + ", file=" + answerFile +
                ", cancelled=" + cancelled.get() + "}";
    }
}

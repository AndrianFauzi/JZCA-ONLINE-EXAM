# LO3 - LMS Submission & Auto-Grading (Java)

## Struktur

```
src/lms/submission/Submission.java        - model data submission (dengan flag cancelled untuk lazy-delete/undo)
src/lms/submission/SubmissionEngine.java  - Queue (FIFO processing) + Stack per-mahasiswa (undo) + HashMap (search)
src/lms/expression/ExpressionEvaluator.java - infixToPostfix() & evaluatePostfix(), iteratif berbasis Deque
src/lms/demo/Main.java                    - demo/uji coba semua method
```

## Cara compile & run

```
javac -d out src/lms/submission/*.java src/lms/expression/*.java src/lms/demo/*.java
java -cp out lms.demo.Main
```

## Yang didemonstrasikan

- `addSubmission()`, `undoSubmission()`, `processSubmission()`, `searchSubmission()` sesuai urutan FIFO, dengan undo soft-delete (lazy deletion) yang tidak merusak urutan queue.
- `infixToPostfix()` dan `evaluatePostfix()` untuk ekspresi sederhana (`A + B * C`) dan ekspresi dengan kurung/presedensi (`(A + B) * (C - 1) ^ 2`).
- Uji ekspresi dengan 50.000 level nesting untuk membuktikan implementasi iteratif (bukan rekursif) tidak menyebabkan `StackOverflowError` seperti pada sistem lama.

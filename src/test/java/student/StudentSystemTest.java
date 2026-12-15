package student;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

public final class StudentSystemTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private interface CheckedAction { void run() throws Exception; }

    private static void rejects(CheckedAction action) throws Exception {
        try {
            action.run();
            throw new AssertionError("Expected invalid input");
        } catch (IllegalArgumentException expected) {
            // Validation succeeded.
        }
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("student-test-");
        try {
            Path file = dir.resolve("students.tsv");
            StudentRepository repo = new StudentRepository(file);
            check(repo.findAll().isEmpty(), "Initially empty");
            repo.add(new Student(" s001 ", "Asha Rao", "CSE"));
            check(repo.find("S001").isPresent(), "Case insensitive lookup");
            rejects(() -> new Student("", "Name", "CSE"));
            rejects(() -> new Student("S002", " ", "CSE"));
            rejects(() -> new Student("S002", "Name\tBad", "CSE"));
            try {
                repo.add(new Student("s001", "Other", "ECE"));
                throw new AssertionError("Duplicate accepted");
            } catch (IllegalArgumentException expected) {
                check(repo.findAll().size() == 1, "Duplicate leaves records unchanged");
            }
            repo.update("s001", "Asha R", "IT");
            StudentRepository reopened = new StudentRepository(file);
            check(reopened.find("S001").orElseThrow().getCourse().equals("IT"), "Persist update");
            rejects(() -> reopened.delete("missing"));
            reopened.delete("S001");
            check(new StudentRepository(file).findAll().isEmpty(), "Persist delete");

            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            String commands = "bad\n1\nS002\nMeera\nCSE\n3\ns002\n4\nS002\nMeera R\n\n5\nS002\nn\n2\n5\nS002\ny\n0\n";
            new Main(reopened, new BufferedReader(new StringReader(commands)),
                    new PrintStream(bytes, true, StandardCharsets.UTF_8)).run();
            String output = bytes.toString(StandardCharsets.UTF_8);
            check(output.contains("Invalid choice.") && output.contains("S002 | Meera R | CSE")
                    && output.contains("Cancelled.") && output.contains("Student deleted.")
                    && output.contains("Goodbye."), "Console workflow");
            new Main(reopened, new BufferedReader(new StringReader("1\n")),
                    new PrintStream(bytes)).run();
            check(reopened.findAll().isEmpty(), "EOF does not add partial data");

            Files.writeString(file, "broken header\n");
            try {
                new StudentRepository(file);
                throw new AssertionError("Corrupt file accepted");
            } catch (IOException expected) {
                check(Files.readString(file).equals("broken header\n"), "Corrupt file preserved");
            }
            System.out.println("All student system tests passed.");
        } finally {
            try (var paths = Files.walk(dir)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
    }
}

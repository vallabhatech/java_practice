package student;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public final class Main {
    private final StudentRepository repository;
    private final BufferedReader input;
    private final PrintStream output;

    public Main(StudentRepository repository, BufferedReader input, PrintStream output) {
        this.repository = repository;
        this.input = input;
        this.output = output;
    }

    private String prompt(String label) throws IOException {
        output.print(label);
        output.flush();
        return input.readLine();
    }

    private String required(String label) throws IOException {
        String line = prompt(label);
        if (line == null) throw new EndOfInput();
        return line;
    }

    private static final class EndOfInput extends IOException {
        private static final long serialVersionUID = 1L;
    }

    public void run() throws IOException {
        while (true) {
            try {
                String choice = required("\n1 Add  2 Display  3 Search  4 Update  5 Delete  0 Exit\nChoice: ").trim();
                switch (choice) {
                    case "1": {
                        String id = required("Student ID: ");
                        String name = required("Name: ");
                        String course = required("Course: ");
                        repository.add(new Student(id, name, course));
                        output.println("Student added.");
                        break;
                    }
                    case "2":
                        if (repository.findAll().isEmpty()) output.println("No students.");
                        else repository.findAll().forEach(output::println);
                        break;
                    case "3": {
                        String id = required("Student ID: ");
                        output.println(repository.find(id).map(Student::toString).orElse("Student not found."));
                        break;
                    }
                    case "4": {
                        String id = required("Student ID: ");
                        Student current = repository.find(id).orElseThrow(() -> new IllegalArgumentException("Student not found."));
                        String name = required("New name (blank to keep): ");
                        String course = required("New course (blank to keep): ");
                        repository.update(id, name.trim().isEmpty() ? current.getName() : name,
                                course.trim().isEmpty() ? current.getCourse() : course);
                        output.println("Student updated.");
                        break;
                    }
                    case "5": {
                        String id = required("Student ID: ");
                        if (!repository.find(id).isPresent()) throw new IllegalArgumentException("Student not found.");
                        String confirmation = required("Delete? (y/N): ");
                        if ("y".equalsIgnoreCase(confirmation.trim())) {
                            repository.delete(id);
                            output.println("Student deleted.");
                        } else output.println("Cancelled.");
                        break;
                    }
                    case "0":
                        output.println("Goodbye.");
                        return;
                    default:
                        output.println("Invalid choice.");
                }
            } catch (EndOfInput ex) {
                output.println("\nGoodbye.");
                return;
            } catch (IllegalArgumentException ex) {
                output.println("Invalid input: " + ex.getMessage());
            } catch (IOException ex) {
                output.println("I/O error: " + ex.getMessage());
                throw ex;
            }
        }
    }

    public static void main(String[] args) {
        if (args.length > 1) {
            System.err.println("Usage: java student.Main [data-file]");
            System.exit(2);
        }
        try {
            Path file = Path.of(args.length == 1 ? args[0] : "data/students.tsv");
            StudentRepository repository = new StudentRepository(file);
            new Main(repository, new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                    System.out).run();
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("Unable to run student management: " + ex.getMessage());
            System.exit(1);
        }
    }
}

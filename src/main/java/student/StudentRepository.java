package student;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class StudentRepository {
    private static final String HEADER = "id\tname\tcourse";
    private final Path file;
    private Map<String, Student> records = new LinkedHashMap<>();

    public StudentRepository(Path file) throws IOException {
        this.file = file.toAbsolutePath().normalize();
        if (Files.exists(this.file)) {
            List<String> lines = Files.readAllLines(this.file, StandardCharsets.UTF_8);
            if (lines.isEmpty() || !HEADER.equals(lines.get(0))) {
                throw new IOException("Invalid student data header: " + this.file);
            }
            for (int i = 1; i < lines.size(); i++) {
                String[] fields = lines.get(i).split("\\t", -1);
                try {
                    if (fields.length != 3) throw new IllegalArgumentException("Expected three fields");
                    Student student = new Student(fields[0], fields[1], fields[2]);
                    if (records.putIfAbsent(student.getId(), student) != null) {
                        throw new IllegalArgumentException("Duplicate ID");
                    }
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Invalid student data at line " + (i + 1), ex);
                }
            }
        }
    }

    public List<Student> findAll() { return new ArrayList<>(records.values()); }

    public Optional<Student> find(String id) {
        return Optional.ofNullable(records.get(Student.normalizeId(id)));
    }

    public void add(Student student) throws IOException {
        if (records.containsKey(student.getId())) throw new IllegalArgumentException("Student ID already exists.");
        Map<String, Student> next = new LinkedHashMap<>(records);
        next.put(student.getId(), student);
        save(next);
    }

    public void update(String id, String name, String course) throws IOException {
        String key = Student.normalizeId(id);
        Student current = records.get(key);
        if (current == null) throw new IllegalArgumentException("Student not found.");
        Map<String, Student> next = new LinkedHashMap<>(records);
        next.put(key, current.withDetails(name, course));
        save(next);
    }

    public void delete(String id) throws IOException {
        String key = Student.normalizeId(id);
        if (!records.containsKey(key)) throw new IllegalArgumentException("Student not found.");
        Map<String, Student> next = new LinkedHashMap<>(records);
        next.remove(key);
        save(next);
    }

    private void save(Map<String, Student> next) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Student student : next.values()) {
            lines.add(student.getId() + "\t" + student.getName() + "\t" + student.getCourse());
        }
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), "students-", ".tmp");
        try {
            Files.write(temp, lines, StandardCharsets.UTF_8);
            try {
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            records = next;
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}

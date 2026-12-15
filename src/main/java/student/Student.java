package student;

import java.util.Locale;
import java.util.Objects;

public class Student {
    private final String id;
    private final String name;
    private final String course;

    public Student(String id, String name, String course) {
        this.id = normalizeId(id);
        this.name = validateText(name, "Name");
        this.course = validateText(course, "Course");
    }

    public static String normalizeId(String value) {
        if (value == null || !value.trim().matches("[A-Za-z0-9_-]{1,40}")) {
            throw new IllegalArgumentException("ID must contain 1–40 letters, digits, underscores or hyphens.");
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private static String validateText(String value, String label) {
        if (value == null || value.trim().isEmpty() || value.trim().length() > 120
                || value.trim().chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException(label + " must contain 1–120 printable characters.");
        }
        return value.trim();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCourse() { return course; }

    public Student withDetails(String newName, String newCourse) {
        return new Student(id, newName, newCourse);
    }

    @Override
    public String toString() {
        return id + " | " + name + " | " + course;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Student && id.equals(((Student) other).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}

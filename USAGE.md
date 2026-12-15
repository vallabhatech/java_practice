# Student Management System usage

Requirements: JDK 17 or newer and Make (optional). No external libraries are needed.

Run `make build`, then `make run`. Enter a menu number and follow the prompts.
IDs are unique and case insensitive. Each student has an ID, name and course.
Updates keep the ID unchanged. Leave a field blank to retain its current value.
Deletion requires confirmation.

Records are saved as UTF-8 tab-separated text in `data/students.tsv`.
To use another location after building, run
`java -cp build/classes student.Main /path/to/students.tsv`.
A malformed existing file is rejected without overwriting it.

Run `make lint test` to compile with warnings treated as errors and run tests.
Run `make clean` to remove compiled files. Student data remains on disk.

Without Make, compile with
`javac --release 17 -d build/classes src/main/java/student/*.java`
and start with `java -cp build/classes student.Main`.

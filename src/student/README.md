# Student CSV utilities (package `student`)

Location: `src/` (StudentCSV, Student, InvalidDataFormatException are in default package)

What this contains
- `Student` - simple model with `fromCSV(String)` and `toString()` returning CSV-formatted line.
- `StudentCSV` - utilities to write, append, and read students from a CSV file. Throws `InvalidDataFormatException` on malformed lines.
- `InvalidDataFormatException` - custom checked exception for CSV parse errors.
- `student.Main` - a sample runner (note: if you moved it to package `student`, keep files under `src/student/`).

Quick compile & run (Windows, cmd.exe)
- If `Main` is in package `student` and StudentCSV/Student are in default package or `student`, ensure their package declarations match their location. To compile all project files:

```cmd
javac -d out src\*.java src\student\*.java
```

- Run the student demo:

```cmd
java -cp out student.Main
```

Notes & troubleshooting
- If you declare `package student;` in `Main.java`, ensure `StudentCSV`, `Student`, and `InvalidDataFormatException` have matching package declarations or are accessible. Mixing default package classes with packaged classes is not recommended.
- `StudentCSV.readAll()` throws `FileNotFoundException` if the CSV file does not exist; create the file or handle the exception in your code.

Suggested improvements
- Move all student-related classes into the `student` package (create `src/student/`) and add `package student;` at the top of each file. This will make compilation and IDE integration easier.
- Add unit tests for CSV parsing and invalid-format handling.


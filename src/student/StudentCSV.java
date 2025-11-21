package student;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class StudentCSV {
    private final File file;

    public StudentCSV(String path) {
        this.file = new File(path);
    }

    public void writeAll(List<Student> students) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, false))) {
            for (Student s : students) {
                bw.write(s.toString());
                bw.newLine();
            }
        }
    }

    public void append(Student student) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            bw.write(student.toString());
            bw.newLine();
        }
    }

    public List<Student> readAll() throws IOException, InvalidDataFormatException {
        if (!file.exists()) {
            throw new FileNotFoundException("CSV file not found: " + file.getAbsolutePath());
        }
        List<Student> students = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNo = 1;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    lineNo++;
                    continue;
                }
                try {
                    students.add(Student.fromCSV(line));
                } catch (InvalidDataFormatException e) {
                    throw new InvalidDataFormatException("Invalid format at line " + lineNo + ": " + e.getMessage(), e);
                }
                lineNo++;
            }
        }
        return students;
    }
}


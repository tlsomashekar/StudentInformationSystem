package student;

import java.util.ArrayList;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        // Demonstrate CSV read/write/append
        //javac -d out src\*.java  compile all java files in src folder to out folder
        //java -cp out student.Main  run student.Main class from out folder

        String csvPath = "students.csv"; // will be created in project root
        StudentCSV csv = new StudentCSV(csvPath);

        try {
            // Write initial students (overwrites)
            List<Student> initial = new ArrayList<>();
            initial.add(new Student("S001", "Alice", 20));
            initial.add(new Student("S002", "Bob", 22));
            csv.writeAll(initial);
            System.out.println("Wrote initial students to " + csvPath);

            // Append a student
            Student newStudent = new Student("S003", "Charlie", 19);
            csv.append(newStudent);
            System.out.println("Appended student: " + newStudent);

            // Read all students
            List<Student> students = csv.readAll();
            System.out.println("Read students from CSV:");
            for (Student s : students) {
                System.out.println("  " + s.getId() + " - " + s.getName() + " - " + s.getAge());
            }

        } catch (java.io.FileNotFoundException e) {
            System.err.println("File not found: " + e.getMessage());
        } catch (InvalidDataFormatException e) {
            System.err.println("Invalid data format: " + e.getMessage());
        } catch (java.io.IOException e) {
            System.err.println("I/O error: " + e.getMessage());
        }
    }
}
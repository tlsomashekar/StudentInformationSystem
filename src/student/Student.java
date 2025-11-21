package student;

public class Student {
    private String id;
    private String name;
    private int age;

    public Student(String id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    @Override
    public String toString() {
        return id + "," + name + "," + age;
    }

    public static Student fromCSV(String line) throws InvalidDataFormatException {
        if (line == null) throw new InvalidDataFormatException("Line is null");
        String[] parts = line.split(",");
        if (parts.length != 3) {
            throw new InvalidDataFormatException("Expected 3 fields (id,name,age) but got " + parts.length + ": " + line);
        }
        String id = parts[0].trim();
        String name = parts[1].trim();
        int age;
        try {
            age = Integer.parseInt(parts[2].trim());
        } catch (NumberFormatException e) {
            throw new InvalidDataFormatException("Age is not a valid integer: '" + parts[2].trim() + "'", e);
        }
        return new Student(id, name, age);
    }
}


import java.sql.*;
import java.util.Scanner;

public class StudentDB {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== STUDENT MANAGEMENT SYSTEM ===");
            System.out.println("1. Add New Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student by ID or Name");
            System.out.println("4. Update Student Details");
            System.out.println("5. Delete Student");
            System.out.println("6. Display Table Metadata");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number between 1 and 7.");
                continue;
            }

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewAllStudents();
                case 3 -> searchStudent();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
                case 6 -> displayMetadata();
                case 7 -> {
                    System.out.println("Exiting Student Management System. Goodbye!");
                    sc.close();
                    return;
                }
                default -> System.out.println("Invalid choice. Please select 1-7.");
            }
        }
    }

    // 1. Add New Student
    private static void addStudent() {
        try {
            System.out.print("Enter Name: ");
            String name = sc.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("Error: Name cannot be empty.");
                return;
            }

            System.out.print("Enter Email: ");
            String email = sc.nextLine().trim();
            if (!email.contains("@") || !email.contains(".")) {
                System.out.println("Error: Invalid email format.");
                return;
            }

            System.out.print("Enter Age: ");
            int age = Integer.parseInt(sc.nextLine().trim());
            if (age <= 0) {
                System.out.println("Error: Age must be greater than 0.");
                return;
            }

            System.out.print("Enter Course: ");
            String course = sc.nextLine().trim();

            System.out.print("Enter Marks: ");
            double marks = Double.parseDouble(sc.nextLine().trim());

            String sql = "INSERT INTO students (name, email, age, course, marks) VALUES (?, ?, ?, ?, ?)";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setInt(3, age);
                ps.setString(4, course);
                ps.setDouble(5, marks);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("Student added successfully!");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter valid numeric values for age and marks.");
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // 2. View All Students (with dynamic headers using ResultSetMetaData)
    private static void viewAllStudents() {
        String sql = "SELECT * FROM students";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            System.out.println("\n----------------------------------------------------------------------------------");
            for (int i = 1; i <= colCount; i++) {
                System.out.printf("%-18s", meta.getColumnName(i).toUpperCase());
            }
            System.out.println("\n----------------------------------------------------------------------------------");

            boolean hasRows = false;
            while (rs.next()) {
                hasRows = true;
                for (int i = 1; i <= colCount; i++) {
                    System.out.printf("%-18s", rs.getString(i));
                }
                System.out.println();
            }

            if (!hasRows) {
                System.out.println("No student records found.");
            }
            System.out.println("----------------------------------------------------------------------------------");

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // 3. Search Student by ID or Name
    private static void searchStudent() {
        System.out.print("Search by (1) ID or (2) Name? Enter 1 or 2: ");
        String option = sc.nextLine().trim();

        String sql;
        if (option.equals("1")) {
            sql = "SELECT * FROM students WHERE id = ?";
        } else if (option.equals("2")) {
            sql = "SELECT * FROM students WHERE name LIKE ?";
        } else {
            System.out.println("Invalid search option.");
            return;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (option.equals("1")) {
                System.out.print("Enter Student ID: ");
                int id = Integer.parseInt(sc.nextLine().trim());
                ps.setInt(1, id);
            } else {
                System.out.print("Enter Student Name: ");
                String name = sc.nextLine().trim();
                ps.setString(1, "%" + name + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.printf("ID: %d | Name: %s | Email: %s | Age: %d | Course: %s | Marks: %.2f%n",
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getInt("age"),
                            rs.getString("course"),
                            rs.getDouble("marks"));
                }
                if (!found) {
                    System.out.println("No matching student found.");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Student ID must be a number.");
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // 4. Update Student Details (Course and Marks)
    private static void updateStudent() {
        try {
            System.out.print("Enter Student ID to update: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            System.out.print("Enter New Course: ");
            String course = sc.nextLine().trim();

            System.out.print("Enter New Marks: ");
            double marks = Double.parseDouble(sc.nextLine().trim());

            String sql = "UPDATE students SET course = ?, marks = ? WHERE id = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, course);
                ps.setDouble(2, marks);
                ps.setInt(3, id);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("Student details updated successfully!");
                } else {
                    System.out.println("Student ID not found.");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // 5. Delete Student
    private static void deleteStudent() {
        try {
            System.out.print("Enter Student ID to delete: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            String sql = "DELETE FROM students WHERE id = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("Student deleted successfully!");
                } else {
                    System.out.println("Student ID not found.");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Student ID must be a number.");
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // 6. Display Table Metadata
    private static void displayMetadata() {
        String sql = "SELECT * FROM students LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            System.out.println("\n=== TABLE METADATA (students) ===");
            System.out.println("Total Columns: " + colCount);
            for (int i = 1; i <= colCount; i++) {
                System.out.printf("Column %d: %-12s | Type: %s%n",
                        i, meta.getColumnName(i), meta.getColumnTypeName(i));
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}
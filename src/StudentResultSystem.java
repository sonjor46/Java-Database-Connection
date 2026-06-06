import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

/**
 * Student Result System - SE-409 Advanced Enterprise Java
 * Uses Java Collections (Array, HashMap) and JDBC.
 */
public class StudentResultSystem {

    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    // Parallel arrays: same index = same student
    private static final int[] STUDENT_IDS = {101, 102, 103, 104};
    private static final String[] STUDENT_NAMES = {
            "Aisha Khan", "Rahul Mehta", "Sara Ali", "James Okafor"
    };

    // HashMap: student ID -> marks in three subjects
    private static final HashMap<Integer, Integer[]> STUDENT_MARKS = new HashMap<>();

    static {
        STUDENT_MARKS.put(101, new Integer[]{85, 78, 92});
        STUDENT_MARKS.put(102, new Integer[]{62, 70, 68});
        STUDENT_MARKS.put(103, new Integer[]{91, 88, 95});
        STUDENT_MARKS.put(104, new Integer[]{45, 52, 48});
    }

    public static void main(String[] args) {
        StudentResultSystem system = new StudentResultSystem();

        System.out.println("=== Student Result System ===\n");
        System.out.println("Processing students from collections...\n");

        try {
            system.setupDatabase();
            system.processAndStoreStudents();
            System.out.println();
            system.displayAllRecords();
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupDatabase() throws SQLException {
        // Embedded H2 file database under ./data
        String url = "jdbc:h2:./data/student_results";
        try (Connection conn = DriverManager.getConnection(url, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS student_results (
                        student_id   INT PRIMARY KEY,
                        student_name VARCHAR(100) NOT NULL,
                        subject1     INT NOT NULL,
                        subject2     INT NOT NULL,
                        subject3     INT NOT NULL,
                        total_marks  INT NOT NULL,
                        grade        VARCHAR(2) NOT NULL
                    )
                    """);
            stmt.execute("DELETE FROM student_results");
        }
    }

    private void processAndStoreStudents() throws SQLException {
        for (Map.Entry<Integer, Integer[]> entry : STUDENT_MARKS.entrySet()) {
            int studentId = entry.getKey();
            Integer[] marks = entry.getValue();
            String name = getNameById(studentId);

            int total = calculateTotal(marks);
            String grade = assignGrade(total);

            System.out.printf(
                    "ID: %d | Name: %s | Marks: %d, %d, %d | Total: %d | Grade: %s%n",
                    studentId, name, marks[0], marks[1], marks[2], total, grade);

            insertStudent(studentId, name, marks, total, grade);
        }
    }

    private String getNameById(int studentId) {
        for (int i = 0; i < STUDENT_IDS.length; i++) {
            if (STUDENT_IDS[i] == studentId) {
                return STUDENT_NAMES[i];
            }
        }
        return "Unknown";
    }

    private int calculateTotal(Integer[] marks) {
        int total = 0;
        for (int mark : marks) {
            total += mark;
        }
        return total;
    }

    /**
     * Grade scale (3 subjects, max 300):
     * A >= 80%, B >= 70%, C >= 60%, D >= 50%, F below 50%
     */
    private String assignGrade(int total) {
        double percentage = (total / 300.0) * 100.0;
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "F";
    }

    private void insertStudent(
            int id, String name, Integer[] marks, int total, String grade)
            throws SQLException {
        String sql =
                "INSERT INTO student_results "
                        + "(student_id, student_name, subject1, subject2, subject3, total_marks, grade) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String url = "jdbc:h2:./data/student_results";
        try (Connection conn = DriverManager.getConnection(url, DB_USER, DB_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setInt(3, marks[0]);
            ps.setInt(4, marks[1]);
            ps.setInt(5, marks[2]);
            ps.setInt(6, total);
            ps.setString(7, grade);
            ps.executeUpdate();
        }
    }

    public void displayAllRecords() throws SQLException {
        String sql =
                "SELECT student_id, student_name, subject1, subject2, subject3, "
                        + "total_marks, grade FROM student_results ORDER BY student_id";

        System.out.println("=== All Records from Database ===\n");
        System.out.printf(
                "%-6s %-16s %-8s %-8s %-8s %-8s %-6s%n",
                "ID", "Name", "Sub1", "Sub2", "Sub3", "Total", "Grade");
        System.out.println("-".repeat(62));

        String url = "jdbc:h2:./data/student_results";
        try (Connection conn = DriverManager.getConnection(url, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.printf(
                        "%-6d %-16s %-8d %-8d %-8d %-8d %-6s%n",
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getInt("subject1"),
                        rs.getInt("subject2"),
                        rs.getInt("subject3"),
                        rs.getInt("total_marks"),
                        rs.getString("grade"));
            }
        }
    }
}

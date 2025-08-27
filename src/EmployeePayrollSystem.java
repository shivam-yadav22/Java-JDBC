import java.sql.*;
import java.util.Scanner;

public class EmployeePayrollSystem {

    private static final String URL = "jdbc:mysql://localhost:3306/payroll_db";
    private static final String USER = "root";
    private static final String PASSWORD = "shivam@123";
    private Connection conn;

    public EmployeePayrollSystem() throws SQLException {
        conn = DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Add employee
    public void addEmployee(String name, String dept, double salary, double bonus, double deduction) throws SQLException {
        String sql = "INSERT INTO employees (name, department, base_salary, bonus, deduction) VALUES (?,?,?,?,?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, name);
        stmt.setString(2, dept);
        stmt.setDouble(3, salary);
        stmt.setDouble(4, bonus);
        stmt.setDouble(5, deduction);
        stmt.executeUpdate();
        System.out.println("✅ Employee added successfully!");
    }

    // Calculate and display salary
    public void generateSalaryReport() throws SQLException {
        String sql = "SELECT id, name, department, base_salary, bonus, deduction, " +
                "(base_salary + bonus - deduction) AS net_salary FROM employees";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        System.out.println("\n--- Employee Salary Report ---");
        while (rs.next()) {
            System.out.printf("ID: %d | Name: %s | Dept: %s | Base: %.2f | Bonus: %.2f | Deduction: %.2f | Net: %.2f\n",
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("department"),
                    rs.getDouble("base_salary"),
                    rs.getDouble("bonus"),
                    rs.getDouble("deduction"),
                    rs.getDouble("net_salary"));
        }
    }

    // Delete employee
    public void deleteEmployee(int id) throws SQLException {
        String sql = "DELETE FROM employees WHERE id = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, id);
        int rows = stmt.executeUpdate();
        if (rows > 0) {
            System.out.println("✅ Employee deleted.");
        } else {
            System.out.println("⚠️ Employee not found.");
        }
    }

    // Close connection
    public void close() throws SQLException {
        if (conn != null) conn.close();
    }

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            EmployeePayrollSystem payroll = new EmployeePayrollSystem();

            while (true) {
                System.out.println("\n=== Employee Payroll System ===");
                System.out.println("1. Add Employee");
                System.out.println("2. Generate Salary Report");
                System.out.println("3. Delete Employee");
                System.out.println("4. Exit");
                System.out.print("Enter choice: ");
                int choice = sc.nextInt();

                switch (choice) {
                    case 1 -> {
                        System.out.print("Enter name: ");
                        String name = sc.next();
                        System.out.print("Enter department: ");
                        String dept = sc.next();
                        System.out.print("Enter base salary: ");
                        double salary = sc.nextDouble();
                        System.out.print("Enter bonus: ");
                        double bonus = sc.nextDouble();
                        System.out.print("Enter deduction: ");
                        double deduction = sc.nextDouble();
                        payroll.addEmployee(name, dept, salary, bonus, deduction);
                    }
                    case 2 -> payroll.generateSalaryReport();
                    case 3 -> {
                        System.out.print("Enter Employee ID to delete: ");
                        int id = sc.nextInt();
                        payroll.deleteEmployee(id);
                    }
                    case 4 -> {
                        payroll.close();
                        System.out.println("👋 Exiting Payroll System...");
                        return;
                    }
                    default -> System.out.println("⚠️ Invalid choice, try again.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

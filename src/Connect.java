import java.sql.*;
public class Connect {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/student";
        String name = "root";
        String password = "shivam@123";
        try {
            Connection con = DriverManager.getConnection(url, name, password);
            System.out.println("connected to the database" );
            System.out.println(con);

        } catch (SQLException e) {
            System.err.println(" not connected to the database" + e.getMessage());
        }
    }
}
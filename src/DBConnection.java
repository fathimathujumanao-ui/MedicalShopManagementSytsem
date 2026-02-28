import java.sql.*;

public class DBConnection {
    static final String DB_URL = "jdbc:mysql://localhost:3306/medicalshop";
    static final String USER = "root";   // your MySQL username
    static final String PASS = "root";   // your MySQL password
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }
}
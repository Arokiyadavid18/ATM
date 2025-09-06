import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/atmdb?serverTimezone=UTC";
    private static final String USER = "atmuser";   // 👈 new user
    private static final String PASSWORD = "atm123"; // 👈 new password

    private static Connection connection;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Database connected successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("❌ Database connection failed.");
        }
    }

    public static Connection getConnection() {
        return connection;
    }
}

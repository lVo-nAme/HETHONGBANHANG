package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String HOST = "localhost";
    private static final String PORT = "1433";
    private static final String DB_NAME = "ShoeStoreDB";
    private static final String USER = "sa";
    private static final String PASSWORD = "YourStrongPassword123!";

    private static final String URL =
            "jdbc:sqlserver://" + HOST + ":" + PORT +
            ";databaseName=" + DB_NAME +
            ";encrypt=true;trustServerCertificate=true;";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Không tìm thấy SQL Server JDBC Driver trong thư mục lib/!", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
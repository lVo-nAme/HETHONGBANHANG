package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String HOST = "localhost";
    private static final String PORT = "1433";
    private static final String DB_NAME = "ShoeStoreDB";
    private static final String USER = "sa";
    private static final String PASSWORD = "123456"; // Doi dung mat khau sa cua ban

    private static final String URL =
            "jdbc:sqlserver://" + HOST + ":" + PORT +
            ";databaseName=" + DB_NAME +
            ";encrypt=true;trustServerCertificate=true;";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Khong tim thay SQL Server JDBC Driver trong thu muc lib/!", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
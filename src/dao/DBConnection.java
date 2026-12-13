package dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    // Connection settings can be overridden with environment variables so
    // credentials don't have to be hard-coded:
    //   CLUB_CONNECT_DB_URL, CLUB_CONNECT_DB_USER, CLUB_CONNECT_DB_PASSWORD
    private static final String URL =
            env("CLUB_CONNECT_DB_URL", "jdbc:mysql://localhost:3306/club_connect1");
    private static final String USER = env("CLUB_CONNECT_DB_USER", "root");
    private static final String PASSWORD = env("CLUB_CONNECT_DB_PASSWORD", "");

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? fallback : value;
    }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

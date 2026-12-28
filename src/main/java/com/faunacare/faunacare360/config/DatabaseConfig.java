package com.faunacare.faunacare360.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConfig {
    private static String url;
    private static String user;
    private static String password;
    private static boolean initialized = false;

    private DatabaseConfig() {}

    public static synchronized void initialize() {
        if (initialized) return;

        Properties props = new Properties();
        try (InputStream in = DatabaseConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (Exception ignored) {}

        String host = System.getenv("FC_DB_HOST") != null ? System.getenv("FC_DB_HOST") : props.getProperty("db.host", "localhost");
        String port = System.getenv("FC_DB_PORT") != null ? System.getenv("FC_DB_PORT") : props.getProperty("db.port", "5432");
        String dbName = System.getenv("FC_DB_NAME") != null ? System.getenv("FC_DB_NAME") : props.getProperty("db.name", "faunacare360");
        
        user = System.getenv("FC_DB_USER") != null ? System.getenv("FC_DB_USER") : props.getProperty("db.user");
        password = System.getenv("FC_DB_PASSWORD") != null ? System.getenv("FC_DB_PASSWORD") : props.getProperty("db.password");
        if (user == null || user.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException("Database credentials are missing. Set FC_DB_USER and FC_DB_PASSWORD or configure db.user/db.password outside the source repository.");
        }

        url = String.format("jdbc:postgresql://%s:%s/%s", host, port, dbName);

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("PostgreSQL JDBC Driver missing from classpath.", e);
        }
        initialized = true;
    }

    public static Connection getConnection() throws SQLException {
        if (!initialized) initialize();
        return DriverManager.getConnection(url, user, password);
    }
}

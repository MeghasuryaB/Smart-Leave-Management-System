package com.lms.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBUtil – centralises JDBC connection management.
 *
 * Configuration: set the four constants below (or externalise them to
 * a properties file / JNDI DataSource in production).
 *
 * Key concepts demonstrated:
 * - JDBC DriverManager
 * - Connection lifecycle (open / close)
 * - Externalising DB config
 */
public class DBUtil {

    // ----------------------------------------------------------------
    // Connection constants – change these to match your MySQL setup
    // ----------------------------------------------------------------
    private static final String DB_URL = "jdbc:mysql://localhost:3306/leave_management"
            + "?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Meghas#1"; // <-- change this
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    // Load driver once when class is initialised
    static {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "MySQL JDBC driver not found: " + e.getMessage());
        }
    }

    /**
     * Returns a fresh JDBC Connection.
     * Always close the connection in a finally block or try-with-resources.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Quietly closes a Connection (null-safe).
     * Use in finally blocks of every DAO method.
     */
    public static void close(Connection con) {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException ignored) {
                /* log in production */ }
        }
    }

    // Utility: hash a password the same way schema.sql does (SHA-256 hex)
    public static String hashPassword(String plain) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(plain.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes)
                sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}

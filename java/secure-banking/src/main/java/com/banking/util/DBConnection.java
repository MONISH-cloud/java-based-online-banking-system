package com.banking.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

import com.banking.security.AESUtil;
import com.banking.security.PasswordUtil;

public class DBConnection {

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(Constants.DB_URL);
            connection.setAutoCommit(true);
        }
        return connection;
    }
    public static Connection getFreshConnection() throws SQLException {
        return DriverManager.getConnection(Constants.DB_URL);
    }

    public static void initializeDatabase() {
        try {
            Connection conn = getConnection();
            String sql = loadSchema();
            Statement stmt = conn.createStatement();
            for (String query : sql.split(";")) {
                String trimmed = query.trim();
                if (!trimmed.isEmpty()) stmt.execute(trimmed);
            }
            System.out.println("Database initialized successfully.");
            seedDemoAccounts();
        } catch (Exception e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void seedDemoAccounts() throws Exception {
        Connection conn = getConnection();
        ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM users WHERE role='DEMO'");
        rs.next();
        if (rs.getInt(1) > 0) return; // already seeded

        String[][] demoUsers = {
            {"Aarav Sharma",   "aarav.sharma@gmail.com",   "DEMO001AARAV",  "50000.00"},
            {"Priya Patel",    "priya.patel@gmail.com",    "DEMO002PRIYA",  "75000.00"},
            {"Rohan Mehta",    "rohan.mehta@gmail.com",    "DEMO003ROHAN",  "30000.00"},
            {"Sneha Iyer",     "sneha.iyer@gmail.com",     "DEMO004SNEHA",  "120000.00"},
            {"Karan Kapoor",   "karan.kapoor@gmail.com",   "DEMO005KARAN",  "95000.00"}
        };

        String insertUser = "INSERT INTO users (full_name, email, password_hash, role) VALUES (?, ?, ?, 'DEMO')";
        String insertAcc  = "INSERT INTO accounts (user_id, account_number, account_type, encrypted_balance, is_demo) VALUES (?, ?, 'SAVINGS', ?, 1)";

        for (String[] u : demoUsers) {
            PreparedStatement ps = conn.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, u[0]);
            ps.setString(2, u[1]);
            ps.setString(3, PasswordUtil.hashPassword("demo1234"));
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            int userId = keys.getInt(1);

            String encBalance = AESUtil.encrypt(u[3], Constants.AES_KEY);
            PreparedStatement pa = conn.prepareStatement(insertAcc);
            pa.setInt(1, userId);
            pa.setString(2, u[2]);
            pa.setString(3, encBalance);
            pa.executeUpdate();
        }
        System.out.println("Demo accounts seeded.");
    }

    private static String loadSchema() throws Exception {
        InputStream is = DBConnection.class.getResourceAsStream("/db/schema.sql");
        if (is == null) throw new Exception("schema.sql not found in resources.");
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
package com.banking.util;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class AuditLogger {

    public static void log(int userId, String action, String details) {
        String sql = "INSERT INTO audit_log (user_id, action, details) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, action);
            stmt.setString(3, details);
            stmt.executeUpdate();
        } catch (Exception e) {
            System.err.println("Audit log error: " + e.getMessage());
        }
    }
}
package com.banking.controller;

import com.banking.model.User;
import com.banking.security.SessionManager;
import com.banking.util.AuditLogger;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.stage.Window;

public abstract class BaseController {

    protected void loadScene(Window window, String fxml) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxml));
            Stage stage = (Stage) window;
            // Reuse the existing scene, just swap the root
            stage.getScene().setRoot(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void handleLogoutBase(Window window) {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) AuditLogger.log(user.getId(), "LOGOUT", "User logged out");
        SessionManager.getInstance().logout();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            Stage stage = (Stage) window;
            stage.getScene().setRoot(root);
            stage.setMaximized(false);
            stage.setWidth(1280);
            stage.setHeight(800);
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
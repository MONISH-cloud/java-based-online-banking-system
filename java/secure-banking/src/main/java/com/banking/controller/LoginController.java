package com.banking.controller;

import com.banking.service.AuthService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both email and password.");
            return;
        }

        AuthService.LoginResult result = authService.login(email, password);

        switch (result) {
            case SUCCESS             -> swapRoot("/fxml/dashboard.fxml", true);
            case INVALID_CREDENTIALS -> errorLabel.setText("Invalid email or password.");
            case ACCOUNT_LOCKED      -> errorLabel.setText("Account locked. Too many failed attempts.");
            case USER_NOT_FOUND      -> errorLabel.setText("No account found with that email.");
        }
    }

    @FXML
    private void handleRegister() {
        swapRoot("/fxml/register.fxml", false);
    }

    private void swapRoot(String fxml, boolean maximize) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxml));
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.getScene().setRoot(root);
            if (maximize) {
                stage.setMaximized(true);
            }
        } catch (Exception e) {
            errorLabel.setText("Navigation error.");
            e.printStackTrace();
        }
    }
}
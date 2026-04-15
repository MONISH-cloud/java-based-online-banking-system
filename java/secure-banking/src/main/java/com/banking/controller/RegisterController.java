package com.banking.controller;

import java.util.Optional;
import java.util.regex.Pattern;

import com.banking.dao.UserDao;
import com.banking.model.User;
import com.banking.service.AccountService;
import com.banking.service.AuthService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RegisterController {

    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;
    @FXML private Label successLabel;

    private final AuthService authService = new AuthService();
    private final AccountService accountService = new AccountService();
    private final UserDao userDao = new UserDao();

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @FXML
    private void handleRegister() {
        String fullName = fullNameField.getText().trim();
        String email    = emailField.getText().trim();
        String password = passwordField.getText();
        String confirm  = confirmPasswordField.getText();

        errorLabel.setText("");
        successLabel.setText("");

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            errorLabel.setText("All fields are required.");
            return;
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            errorLabel.setText("Please enter a valid email address.");
            return;
        }
        if (password.length() < 6) {
            errorLabel.setText("Password must be at least 6 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            errorLabel.setText("Passwords do not match.");
            return;
        }

        boolean registered = authService.register(fullName, email, password);
        if (!registered) {
            errorLabel.setText("Email already in use. Try a different one.");
            return;
        }

        Optional<User> user = userDao.findByEmail(email);
        user.ifPresent(u -> accountService.createAccount(u.getId(), "SAVINGS"));

        successLabel.setText("Account created! Redirecting to login...");
        new Thread(() -> {
            try {
                Thread.sleep(1500);
                javafx.application.Platform.runLater(this::loadLogin);
            } catch (InterruptedException ignored) {}
        }).start();
    }

    @FXML
    private void handleBack() { loadLogin(); }

   private void loadLogin() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            Stage stage = (Stage) emailField.getScene().getWindow();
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
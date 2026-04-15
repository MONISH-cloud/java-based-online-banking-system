package com.banking.controller;

import com.banking.dao.UserDao;
import com.banking.model.User;
import com.banking.security.PasswordUtil;
import com.banking.security.SessionManager;
import com.banking.util.AuditLogger;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

public class SetPinController extends BaseController {
    @FXML private PasswordField pinField;
    @FXML private PasswordField confirmPinField;
    @FXML private Label errorLabel;
    @FXML private Label successLabel;

    private final UserDao userDao = new UserDao();

    @FXML
    private void handleSavePin() {
        errorLabel.setText("");
        successLabel.setText("");

        String pin = pinField.getText().trim();
        String confirm = confirmPinField.getText().trim();

        if (pin.isEmpty() || confirm.isEmpty()) {
            errorLabel.setText("Both fields are required.");
            return;
        }
        if (!pin.matches("\\d{4,6}")) {
            errorLabel.setText("PIN must be 4 to 6 digits only.");
            return;
        }
        if (!pin.equals(confirm)) {
            errorLabel.setText("PINs do not match.");
            return;
        }

        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        String hashedPin = PasswordUtil.hashPassword(pin);
        boolean saved = userDao.updateTransactionPin(user.getId(), hashedPin);

        if (saved) {
            user.setTransactionPin(hashedPin);
            successLabel.setText("Transaction PIN set successfully.");
            pinField.clear();
            confirmPinField.clear();
            AuditLogger.log(user.getId(), "PIN_SET", "User set transaction PIN");
        } else {
            errorLabel.setText("Failed to save PIN. Try again.");
        }
    }

    @FXML private void showDashboard() { loadScene(pinField.getScene().getWindow(), "/fxml/dashboard.fxml"); }
    @FXML private void showAddAccount() { loadScene(pinField.getScene().getWindow(), "/fxml/addaccount.fxml"); }
    @FXML private void showDeposit() { loadScene(pinField.getScene().getWindow(), "/fxml/deposit.fxml"); }
    @FXML private void showTransfer() { loadScene(pinField.getScene().getWindow(), "/fxml/transfer.fxml"); }
    @FXML private void showHistory() { loadScene(pinField.getScene().getWindow(), "/fxml/history.fxml"); }
    @FXML private void showSetPin() {}
    @FXML private void handleLogout() { handleLogoutBase(pinField.getScene().getWindow()); }

    
   

    private void loadScene(String fxml, int width, int height) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxml));
            Stage stage = (Stage) pinField.getScene().getWindow();
            stage.setScene(new Scene(root, width, height));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
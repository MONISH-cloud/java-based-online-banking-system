package com.banking.controller;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import com.banking.model.Account;
import com.banking.model.User;
import com.banking.security.SessionManager;
import com.banking.service.AccountService;
import com.banking.util.AuditLogger;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

public class AddAccountController extends BaseController implements Initializable {

    @FXML private ComboBox<String> accountTypeCombo;
    @FXML private Label errorLabel;
    @FXML private Label successLabel;
    @FXML private Label accountNumberLabel;

    private final AccountService accountService = new AccountService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        accountTypeCombo.getItems().addAll("SAVINGS", "CURRENT", "FIXED DEPOSIT");
        accountTypeCombo.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleAddAccount() {
        errorLabel.setText("");
        successLabel.setText("");
        accountNumberLabel.setText("");

        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        String type = accountTypeCombo.getValue();

        // Limit to 3 accounts per user
        List<Account> existing = accountService.getAccountsByUser(user.getId());
        if (existing.size() >= 3) {
            errorLabel.setText("Maximum of 3 accounts allowed per user.");
            return;
        }

        boolean created = accountService.createAccount(user.getId(), type);
        if (created) {
            List<Account> updated = accountService.getAccountsByUser(user.getId());
            Account newest = updated.get(updated.size() - 1);
            successLabel.setText(type + " account created successfully!");
            accountNumberLabel.setText("Account Number: " + newest.getAccountNumber());
            AuditLogger.log(user.getId(), "ACCOUNT_CREATED", "New " + type + " account opened");
        } else {
            errorLabel.setText("Failed to create account. Try again.");
        }
    }

    @FXML private void showDashboard() { loadScene(accountTypeCombo.getScene().getWindow(), "/fxml/dashboard.fxml"); }
    @FXML private void showAddAccount() {}
    @FXML private void showDeposit() { loadScene(accountTypeCombo.getScene().getWindow(), "/fxml/deposit.fxml"); }
    @FXML private void showTransfer() { loadScene(accountTypeCombo.getScene().getWindow(), "/fxml/transfer.fxml"); }
    @FXML private void showHistory() { loadScene(accountTypeCombo.getScene().getWindow(), "/fxml/history.fxml"); }
    @FXML private void showSetPin() { loadScene(accountTypeCombo.getScene().getWindow(), "/fxml/setpin.fxml"); }
    @FXML private void handleLogout() { handleLogoutBase(accountTypeCombo.getScene().getWindow()); }
}
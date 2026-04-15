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
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class DepositController extends BaseController implements Initializable {
    @FXML private ComboBox<String> accountCombo;
    @FXML private TextField amountField;
    @FXML private Label errorLabel;
    @FXML private Label successLabel;

    private final AccountService accountService = new AccountService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) {
            List<Account> accounts = accountService.getAccountsByUser(user.getId());
            for (Account acc : accounts) accountCombo.getItems().add(acc.getAccountNumber());
            if (!accountCombo.getItems().isEmpty()) accountCombo.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void handleDeposit() {
        processTransaction(true);
    }

    @FXML
    private void handleWithdraw() {
        processTransaction(false);
    }

    private void processTransaction(boolean isDeposit) {
        errorLabel.setText("");
        successLabel.setText("");

        String accountNumber = accountCombo.getValue();
        String amountText = amountField.getText().trim();

        if (accountNumber == null || amountText.isEmpty()) {
            errorLabel.setText("Please select an account and enter an amount.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            errorLabel.setText("Please enter a valid positive amount.");
            return;
        }

        boolean success = isDeposit
                ? accountService.deposit(accountNumber, amount)
                : accountService.withdraw(accountNumber, amount);

        if (success) {
            String action = isDeposit ? "DEPOSIT" : "WITHDRAWAL";
            String msg = isDeposit
                    ? String.format("Successfully deposited ₹%.2f", amount)
                    : String.format("Successfully withdrew ₹%.2f", amount);
            successLabel.setText(msg);
            amountField.clear();
            User user = SessionManager.getInstance().getCurrentUser();
            if (user != null) AuditLogger.log(user.getId(), action,
                    String.format("%s of %.2f on account %s", action, amount, accountNumber));
        } else {
            errorLabel.setText(isDeposit ? "Deposit failed." : "Withdrawal failed. Check your balance.");
        }
    }

    @FXML private void showDashboard() { loadScene(amountField.getScene().getWindow(), "/fxml/dashboard.fxml"); }
    @FXML private void showAddAccount() { loadScene(amountField.getScene().getWindow(), "/fxml/addaccount.fxml"); }
    @FXML private void showDeposit() {}
    @FXML private void showTransfer() { loadScene(amountField.getScene().getWindow(), "/fxml/transfer.fxml"); }
    @FXML private void showHistory() { loadScene(amountField.getScene().getWindow(), "/fxml/history.fxml"); }
    @FXML private void showSetPin() { loadScene(amountField.getScene().getWindow(), "/fxml/setpin.fxml"); }
    @FXML private void handleLogout() { handleLogoutBase(amountField.getScene().getWindow()); }

   

    private void loadScene(String fxml, int width, int height) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxml));
            Stage stage = (Stage) amountField.getScene().getWindow();
            stage.setScene(new Scene(root, width, height));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
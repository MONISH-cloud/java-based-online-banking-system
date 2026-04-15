package com.banking.controller;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import com.banking.model.Account;
import com.banking.model.User;
import com.banking.security.PasswordUtil;
import com.banking.security.SessionManager;
import com.banking.service.AccountService;
import com.banking.service.TransferService;
import com.banking.util.AuditLogger;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class TransferController extends BaseController implements Initializable {

    @FXML private ComboBox<String> fromAccountCombo;
    @FXML private TextField        toAccountField;
    @FXML private TextField        amountField;
    @FXML private PasswordField    pinField;
    @FXML private Label            errorLabel;
    @FXML private Label            successLabel;
    @FXML private Label            balanceLabel;

    private final AccountService  accountService  = new AccountService();
    private final TransferService transferService = new TransferService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) {
            List<Account> accounts = accountService.getAccountsByUser(user.getId());
            for (Account acc : accounts) fromAccountCombo.getItems().add(acc.getAccountNumber());
            if (!fromAccountCombo.getItems().isEmpty()) {
                fromAccountCombo.getSelectionModel().selectFirst();
                updateBalanceDisplay();
            }
        }
        fromAccountCombo.setOnAction(e -> updateBalanceDisplay());
    }

    private void updateBalanceDisplay() {
        String selected = fromAccountCombo.getValue();
        if (selected == null) return;
        accountService.getAccountByNumber(selected).ifPresent(acc -> {
            double bal = accountService.getDecryptedBalance(acc);
            balanceLabel.setText(String.format("Available balance: Rs. %.2f", bal));
        });
    }

    @FXML
    private void handleTransfer() {
        errorLabel.setText("");
        successLabel.setText("");

        String fromAccount = fromAccountCombo.getValue();
        String toAccount   = toAccountField.getText().trim();
        String amountText  = amountField.getText().trim();
        String pin         = pinField.getText().trim();

        // ── Field validation ──
        if (fromAccount == null) {
            errorLabel.setText("Please select a source account.");
            return;
        }
        if (toAccount.isEmpty()) {
            errorLabel.setText("Please enter a destination account number.");
            return;
        }
        if (amountText.isEmpty()) {
            errorLabel.setText("Please enter an amount to transfer.");
            return;
        }

        // ── Amount validation ──
        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                errorLabel.setText("Amount must be greater than zero.");
                return;
            }
            if (amount > 1_000_000) {
                errorLabel.setText("Amount exceeds maximum transfer limit of Rs. 10,00,000.");
                return;
            }
        } catch (NumberFormatException e) {
            errorLabel.setText("Invalid amount. Please enter a valid number.");
            return;
        }

        // ── PIN validation ──
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        if (user.hasPin()) {
            if (pin.isEmpty()) {
                errorLabel.setText("Transaction PIN is required. Set it from the menu.");
                return;
            }
            if (!PasswordUtil.verifyPassword(pin, user.getTransactionPin())) {
                errorLabel.setText("Incorrect transaction PIN. Transfer blocked.");
                AuditLogger.log(user.getId(), "WRONG_PIN",
                        "Wrong PIN entered for transfer attempt from " + fromAccount);
                return;
            }
        }

        // ── Execute transfer ──
        TransferService.TransferResult result =
                transferService.transfer(fromAccount, toAccount, amount);

        switch (result) {
            case SUCCESS -> {
                successLabel.setText(String.format(
                        "Successfully transferred Rs. %.2f to account %s", amount, toAccount));
                toAccountField.clear();
                amountField.clear();
                pinField.clear();
                updateBalanceDisplay();
                AuditLogger.log(user.getId(), "TRANSFER",
                        String.format("Transferred %.2f from %s to %s",
                                amount, fromAccount, toAccount));
            }
            case INSUFFICIENT_FUNDS ->
                errorLabel.setText(String.format(
                        "Insufficient funds. Please deposit more before transferring Rs. %.2f.", amount));
            case SENDER_ACCOUNT_NOT_FOUND ->
                errorLabel.setText("Your source account could not be found. Please refresh.");
            case RECEIVER_ACCOUNT_NOT_FOUND ->
                errorLabel.setText("Destination account '" + toAccount + "' does not exist. Check the account number.");
            case SAME_ACCOUNT ->
                errorLabel.setText("You cannot transfer funds to the same account.");
            case INVALID_AMOUNT ->
                errorLabel.setText("Invalid transfer amount.");
            case ENCRYPTION_ERROR ->
                errorLabel.setText("Security error during transfer. Please try again.");
            case DB_ERROR ->
                errorLabel.setText("Transfer failed due to a system error. No money was deducted.");
        }
    }

    @FXML private void showDashboard()    { loadScene(toAccountField.getScene().getWindow(), "/fxml/dashboard.fxml"); }
    @FXML private void showAddAccount()   { loadScene(toAccountField.getScene().getWindow(), "/fxml/addaccount.fxml"); }
    @FXML private void showDeposit()      { loadScene(toAccountField.getScene().getWindow(), "/fxml/deposit.fxml"); }
    @FXML private void showTransfer()     {}
    @FXML private void showHistory()      { loadScene(toAccountField.getScene().getWindow(), "/fxml/history.fxml"); }
    @FXML private void showSetPin()       { loadScene(toAccountField.getScene().getWindow(), "/fxml/setpin.fxml"); }
    @FXML private void showDemoAccounts() { loadScene(toAccountField.getScene().getWindow(), "/fxml/demo.fxml"); }
    @FXML private void handleLogout()     { handleLogoutBase(toAccountField.getScene().getWindow()); }
}
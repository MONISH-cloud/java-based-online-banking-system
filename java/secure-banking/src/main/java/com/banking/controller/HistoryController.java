package com.banking.controller;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.User;
import com.banking.security.AESUtil;
import com.banking.security.SessionManager;
import com.banking.service.AccountService;
import com.banking.service.PdfExportService;
import com.banking.service.TransferService;
import com.banking.util.AuditLogger;
import com.banking.util.Constants;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class HistoryController extends BaseController implements Initializable {

    @FXML private ComboBox<String> accountCombo;
    @FXML private TableView<Transaction> transactionTable;
    @FXML private TableColumn<Transaction, String> dateCol;
    @FXML private TableColumn<Transaction, String> typeCol;
    @FXML private TableColumn<Transaction, String> amountCol;
    @FXML private TableColumn<Transaction, String> descCol;

    private final AccountService  accountService  = new AccountService();
    private final TransferService transferService = new TransferService();
    private final PdfExportService pdfService     = new PdfExportService();
    private List<Account> userAccounts;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        dateCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCreatedAt()));
        typeCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTransactionType()));
        amountCol.setCellValueFactory(cell -> {
            try {
                String decrypted = AESUtil.decrypt(
                        cell.getValue().getEncryptedAmount(), Constants.AES_KEY);
                return new SimpleStringProperty(
                        "Rs. " + String.format("%.2f", Double.parseDouble(decrypted)));
            } catch (Exception e) {
                return new SimpleStringProperty("N/A");
            }
        });
        descCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDescription()));

        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) {
            userAccounts = accountService.getAccountsByUser(user.getId());
            for (Account acc : userAccounts) accountCombo.getItems().add(acc.getAccountNumber());
            if (!accountCombo.getItems().isEmpty()) {
                accountCombo.getSelectionModel().selectFirst();
                loadTransactions();
            }
            AuditLogger.log(user.getId(), "HISTORY_VIEW", "User viewed transaction history");
        }
    }

    @FXML
    public void loadTransactions() {
        String selected = accountCombo.getValue();
        if (selected == null || userAccounts == null) return;
        userAccounts.stream()
                .filter(a -> a.getAccountNumber().equals(selected))
                .findFirst()
                .ifPresent(account -> {
                    List<Transaction> txs = transferService.getTransactionHistory(account.getId());
                    transactionTable.setItems(FXCollections.observableArrayList(txs));
                });
    }

    @FXML
    private void handleDownloadPdf() {
        String selected = accountCombo.getValue();
        if (selected == null || userAccounts == null) {
            showAlert(Alert.AlertType.WARNING, "No Account Selected",
                    "Please select an account before downloading.");
            return;
        }

        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        userAccounts.stream()
                .filter(a -> a.getAccountNumber().equals(selected))
                .findFirst()
                .ifPresent(account -> {
                    try {
                        List<Transaction> txs = transferService.getTransactionHistory(account.getId());
                        String path = pdfService.exportTransactionHistory(user, account, txs);
                        AuditLogger.log(user.getId(), "PDF_EXPORT",
                                "Statement exported for " + selected);
                        showAlert(Alert.AlertType.INFORMATION, "Statement Downloaded",
                                "Your statement has been saved to:\n\n" + path);
                    } catch (Exception e) {
                        showAlert(Alert.AlertType.ERROR, "Export Failed",
                                "Could not generate PDF:\n" + e.getMessage());
                        e.printStackTrace();
                    }
                });
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML private void showDashboard()    { loadScene(accountCombo.getScene().getWindow(), "/fxml/dashboard.fxml"); }
    @FXML private void showAddAccount()   { loadScene(accountCombo.getScene().getWindow(), "/fxml/addaccount.fxml"); }
    @FXML private void showDeposit()      { loadScene(accountCombo.getScene().getWindow(), "/fxml/deposit.fxml"); }
    @FXML private void showTransfer()     { loadScene(accountCombo.getScene().getWindow(), "/fxml/transfer.fxml"); }
    @FXML private void showHistory()      {}
    @FXML private void showSetPin()       { loadScene(accountCombo.getScene().getWindow(), "/fxml/setpin.fxml"); }
    @FXML private void showDemoAccounts() { loadScene(accountCombo.getScene().getWindow(), "/fxml/demo.fxml"); }
    @FXML private void handleLogout()     { handleLogoutBase(accountCombo.getScene().getWindow()); }
}
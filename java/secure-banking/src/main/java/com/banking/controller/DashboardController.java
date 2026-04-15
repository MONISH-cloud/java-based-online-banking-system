package com.banking.controller;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import com.banking.dao.AccountDao;
import com.banking.dao.UserDao;
import com.banking.model.Account;
import com.banking.model.User;
import com.banking.security.SessionManager;
import com.banking.service.AccountService;
import com.banking.util.AuditLogger;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class DashboardController extends BaseController implements Initializable {

    @FXML private Label welcomeLabel;
    @FXML private VBox accountsContainer;
    @FXML private Label statusLabel;

    private final AccountService accountService = new AccountService();
    private final UserDao userDao = new UserDao();
    private final AccountDao accountDao = new AccountDao();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Welcome, " + user.getFullName());
            loadAccounts(user);
            AuditLogger.log(user.getId(), "DASHBOARD_VIEW", "User viewed dashboard");
        }
    }

    private void loadAccounts(User user) {
        accountsContainer.getChildren().clear();
        List<Account> accounts = accountService.getAccountsByUser(user.getId());
        if (accounts.isEmpty()) {
            statusLabel.setText("No accounts found. Click 'Add Account' to create one.");
            return;
        }
        statusLabel.setText("");
        for (Account account : accounts) {
            double balance = accountService.getDecryptedBalance(account);
            accountsContainer.getChildren().add(createAccountCard(account, balance));
        }
    }

    private HBox createAccountCard(Account account, double balance) {
        HBox card = new HBox();
        card.setSpacing(0);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                      "-fx-border-color: #e0e0e0; -fx-border-radius: 12; -fx-effect: null;");

        // Color strip on left
        VBox strip = new VBox();
        strip.setPrefWidth(8);
        strip.setStyle("-fx-background-color: #2980b9; -fx-background-radius: 12 0 0 12;");

        VBox content = new VBox(8);
        content.setStyle("-fx-padding: 20 24 20 24;");
        HBox.setHgrow(content, Priority.ALWAYS);

        HBox top = new HBox();
        Label accNumber = new Label(account.getAccountNumber());
        accNumber.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label balanceLabel = new Label(String.format("₹ %.2f", balance));
        balanceLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        top.getChildren().addAll(accNumber, spacer, balanceLabel);

        Label accType = new Label(account.getAccountType() + " Account  •  Since " + account.getCreatedAt().substring(0, 10));
        accType.setStyle("-fx-font-size: 12px; -fx-text-fill: #95a5a6;");

        content.getChildren().addAll(top, accType);
        card.getChildren().addAll(strip, content);
        return card;
    }

    @FXML private void showDashboard() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) loadAccounts(user);
    }

    @FXML private void showDemoAccounts() {
        loadScene(welcomeLabel.getScene().getWindow(), "/fxml/demo.fxml");
    }

    @FXML private void showAddAccount()  { loadScene(welcomeLabel.getScene().getWindow(), "/fxml/addaccount.fxml"); }
    @FXML private void showDeposit()     { loadScene(welcomeLabel.getScene().getWindow(), "/fxml/deposit.fxml"); }
    @FXML private void showTransfer()    { loadScene(welcomeLabel.getScene().getWindow(), "/fxml/transfer.fxml"); }
    @FXML private void showHistory()     { loadScene(welcomeLabel.getScene().getWindow(), "/fxml/history.fxml"); }
    @FXML private void showSetPin()      { loadScene(welcomeLabel.getScene().getWindow(), "/fxml/setpin.fxml"); }
    @FXML private void handleLogout()    { handleLogoutBase(welcomeLabel.getScene().getWindow()); }
}
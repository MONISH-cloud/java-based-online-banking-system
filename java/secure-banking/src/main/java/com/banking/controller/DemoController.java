package com.banking.controller;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import com.banking.dao.AccountDao;
import com.banking.dao.UserDao;
import com.banking.model.Account;
import com.banking.model.User;
import com.banking.service.AccountService;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class DemoController extends BaseController implements Initializable {

    @FXML private VBox demoContainer;

    private final AccountService accountService = new AccountService();
    private final UserDao userDao = new UserDao();
    private final AccountDao accountDao = new AccountDao();

    private static final String[] DEMO_EMAILS = {
        "aarav.sharma@gmail.com",
        "priya.patel@gmail.com",
        "rohan.mehta@gmail.com",
        "sneha.iyer@gmail.com",
        "karan.kapoor@gmail.com"
    };

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        demoContainer.getChildren().clear();
        for (String email : DEMO_EMAILS) {
            Optional<User> userOpt = userDao.findByEmail(email);
            userOpt.ifPresent(user -> {
                List<Account> accounts = accountService.getAccountsByUser(user.getId());
                if (!accounts.isEmpty()) {
                    Account acc = accounts.get(0);
                    double balance = accountService.getDecryptedBalance(acc);
                    demoContainer.getChildren().add(createDemoCard(user, acc, balance));
                }
            });
        }
    }

    private HBox createDemoCard(User user, Account account, double balance) {
        HBox card = new HBox();
        card.setSpacing(0);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                      "-fx-border-color: #e0e0e0; -fx-border-radius: 12;");

        VBox strip = new VBox();
        strip.setPrefWidth(8);
        strip.setStyle("-fx-background-color: #f39c12; -fx-background-radius: 12 0 0 12;");

        VBox content = new VBox(8);
        content.setStyle("-fx-padding: 18 24 18 24;");
        HBox.setHgrow(content, Priority.ALWAYS);

        HBox topRow = new HBox();
        VBox nameBox = new VBox(4);
        Label nameLabel = new Label(user.getFullName());
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        Label emailLabel = new Label(user.getEmail());
        emailLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
        nameBox.getChildren().addAll(nameLabel, emailLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox balanceBox = new VBox(2);
        balanceBox.setStyle("-fx-alignment: CENTER_RIGHT;");
        Label balanceLabel = new Label(String.format("₹ %.2f", balance));
        balanceLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        Label balanceHint = new Label("Current Balance");
        balanceHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #95a5a6;");
        balanceBox.getChildren().addAll(balanceLabel, balanceHint);

        topRow.getChildren().addAll(nameBox, spacer, balanceBox);

        HBox accRow = new HBox(16);
        Label accLabel = new Label("Account:  " + account.getAccountNumber());
        accLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #2980b9; -fx-font-weight: bold;");
        Label typeLabel = new Label(account.getAccountType());
        typeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #95a5a6; " +
                           "-fx-background-color: #eaf2ff; -fx-padding: 2 8; -fx-background-radius: 4;");
        accRow.getChildren().addAll(accLabel, typeLabel);

        content.getChildren().addAll(topRow, accRow);
        card.getChildren().addAll(strip, content);
        return card;
    }

    @FXML private void showDashboard()    { loadScene(demoContainer.getScene().getWindow(), "/fxml/dashboard.fxml"); }
    @FXML private void showAddAccount()   { loadScene(demoContainer.getScene().getWindow(), "/fxml/addaccount.fxml"); }
    @FXML private void showDeposit()      { loadScene(demoContainer.getScene().getWindow(), "/fxml/deposit.fxml"); }
    @FXML private void showTransfer()     { loadScene(demoContainer.getScene().getWindow(), "/fxml/transfer.fxml"); }
    @FXML private void showHistory()      { loadScene(demoContainer.getScene().getWindow(), "/fxml/history.fxml"); }
    @FXML private void showSetPin()       { loadScene(demoContainer.getScene().getWindow(), "/fxml/setpin.fxml"); }
    @FXML private void showDemoAccounts() {}
    @FXML private void handleLogout()     { handleLogoutBase(demoContainer.getScene().getWindow()); }
}
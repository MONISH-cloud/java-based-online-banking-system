package com.banking.model;

public class Account {

    private int id;
    private int userId;
    private String accountNumber;
    private String accountType;
    private String encryptedBalance;
    private String createdAt;

    public Account() {}

    public Account(int id, int userId, String accountNumber, String accountType,
                   String encryptedBalance, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.encryptedBalance = encryptedBalance;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public String getEncryptedBalance() { return encryptedBalance; }
    public void setEncryptedBalance(String encryptedBalance) { this.encryptedBalance = encryptedBalance; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Account{id=" + id + ", accountNumber='" + accountNumber + "', type='" + accountType + "'}";
    }
}
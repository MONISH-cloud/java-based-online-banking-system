package com.banking.model;

public class Transaction {

    private int id;
    private int fromAccountId;
    private int toAccountId;
    private String encryptedAmount;
    private String transactionType;
    private String description;
    private String createdAt;

    public Transaction() {}

    public Transaction(int id, int fromAccountId, int toAccountId, String encryptedAmount,
                       String transactionType, String description, String createdAt) {
        this.id = id;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.encryptedAmount = encryptedAmount;
        this.transactionType = transactionType;
        this.description = description;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFromAccountId() { return fromAccountId; }
    public void setFromAccountId(int fromAccountId) { this.fromAccountId = fromAccountId; }

    public int getToAccountId() { return toAccountId; }
    public void setToAccountId(int toAccountId) { this.toAccountId = toAccountId; }

    public String getEncryptedAmount() { return encryptedAmount; }
    public void setEncryptedAmount(String encryptedAmount) { this.encryptedAmount = encryptedAmount; }

    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Transaction{id=" + id + ", type='" + transactionType + "', createdAt='" + createdAt + "'}";
    }
}
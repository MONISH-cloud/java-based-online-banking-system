package com.banking.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.banking.dao.AccountDao;
import com.banking.dao.TransactionDao;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.security.AESUtil;
import com.banking.util.Constants;

public class AccountService {

    private final AccountDao accountDao = new AccountDao();
    private final TransactionDao transactionDao = new TransactionDao();

    public boolean createAccount(int userId, String accountType) {
        try {
            String accountNumber = generateAccountNumber();
            String encryptedBalance = AESUtil.encrypt("0.00", Constants.AES_KEY);
            Account account = new Account();
            account.setUserId(userId);
            account.setAccountNumber(accountNumber);
            account.setAccountType(accountType);
            account.setEncryptedBalance(encryptedBalance);
            return accountDao.createAccount(account);
        } catch (Exception e) {
            System.err.println("Error creating account: " + e.getMessage());
            return false;
        }
    }

    public List<Account> getAccountsByUser(int userId) {
        return accountDao.findByUserId(userId);
    }

    public Optional<Account> getAccountByNumber(String accountNumber) {
        return accountDao.findByAccountNumber(accountNumber);
    }

    public double getDecryptedBalance(Account account) {
        try {
            String decrypted = AESUtil.decrypt(account.getEncryptedBalance(), Constants.AES_KEY);
            return Double.parseDouble(decrypted);
        } catch (Exception e) {
            System.err.println("Error decrypting balance: " + e.getMessage());
            return 0.0;
        }
    }

    public boolean updateBalance(Account account, double newBalance) {
        try {
            String encrypted = AESUtil.encrypt(String.valueOf(newBalance), Constants.AES_KEY);
            return accountDao.updateBalance(account.getId(), encrypted);
        } catch (Exception e) {
            System.err.println("Error updating balance: " + e.getMessage());
            return false;
        }
    }

    public boolean deposit(String accountNumber, double amount) {
        Optional<Account> opt = accountDao.findByAccountNumber(accountNumber);
        if (opt.isEmpty() || amount <= 0) return false;
        Account account = opt.get();
        double newBalance = getDecryptedBalance(account) + amount;
        boolean updated = updateBalance(account, newBalance);
        if (updated) recordTransaction(account.getId(), account.getId(), amount, "DEPOSIT",
                "Deposit to " + accountNumber);
        return updated;
    }

    public boolean withdraw(String accountNumber, double amount) {
        Optional<Account> opt = accountDao.findByAccountNumber(accountNumber);
        if (opt.isEmpty() || amount <= 0) return false;
        Account account = opt.get();
        double currentBalance = getDecryptedBalance(account);
        if (currentBalance < amount) return false;
        boolean updated = updateBalance(account, currentBalance - amount);
        if (updated) recordTransaction(account.getId(), account.getId(), amount, "WITHDRAWAL",
                "Withdrawal from " + accountNumber);
        return updated;
    }

    private void recordTransaction(int fromId, int toId, double amount, String type, String desc) {
        try {
            Transaction tx = new Transaction();
            tx.setFromAccountId(fromId);
            tx.setToAccountId(toId);
            tx.setEncryptedAmount(AESUtil.encrypt(String.valueOf(amount), Constants.AES_KEY));
            tx.setTransactionType(type);
            tx.setDescription(desc);
            transactionDao.createTransaction(tx);
        } catch (Exception e) {
            System.err.println("Error recording transaction: " + e.getMessage());
        }
    }

    private String generateAccountNumber() {
        return "ACC" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
    }
}
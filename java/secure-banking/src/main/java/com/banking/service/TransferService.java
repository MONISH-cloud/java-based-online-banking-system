package com.banking.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

import com.banking.dao.TransactionDao;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.security.AESUtil;
import com.banking.util.Constants;
import com.banking.util.DBConnection;

public class TransferService {

    private final AccountService accountService = new AccountService();
    private final TransactionDao transactionDao = new TransactionDao();

    public enum TransferResult {
        SUCCESS,
        INSUFFICIENT_FUNDS,
        SENDER_ACCOUNT_NOT_FOUND,
        RECEIVER_ACCOUNT_NOT_FOUND,
        SAME_ACCOUNT,
        INVALID_AMOUNT,
        ENCRYPTION_ERROR,
        DB_ERROR
    }

    public TransferResult transfer(String fromAccountNumber,
                                   String toAccountNumber,
                                   double amount) {

        // ── Validations ──
        if (amount <= 0)
            return TransferResult.INVALID_AMOUNT;
        if (fromAccountNumber.equals(toAccountNumber))
            return TransferResult.SAME_ACCOUNT;

        Optional<Account> fromOpt = accountService.getAccountByNumber(fromAccountNumber);
        if (fromOpt.isEmpty())
            return TransferResult.SENDER_ACCOUNT_NOT_FOUND;

        Optional<Account> toOpt = accountService.getAccountByNumber(toAccountNumber);
        if (toOpt.isEmpty())
            return TransferResult.RECEIVER_ACCOUNT_NOT_FOUND;

        Account from = fromOpt.get();
        Account to   = toOpt.get();

        // ── Decrypt balances ──
        double fromBalance, toBalance;
        try {
            fromBalance = accountService.getDecryptedBalance(from);
            toBalance   = accountService.getDecryptedBalance(to);
        } catch (Exception e) {
            System.err.println("Decryption error: " + e.getMessage());
            return TransferResult.ENCRYPTION_ERROR;
        }

        if (fromBalance < amount)
            return TransferResult.INSUFFICIENT_FUNDS;

        // ── Atomic transfer using a dedicated fresh connection ──
        Connection conn = null;
        try {
            conn = DBConnection.getFreshConnection();
            conn.setAutoCommit(false);

            // Encrypt new balances
            String newFromEncrypted = AESUtil.encrypt(
                    String.valueOf(fromBalance - amount), Constants.AES_KEY);
            String newToEncrypted = AESUtil.encrypt(
                    String.valueOf(toBalance + amount), Constants.AES_KEY);

            // Update sender balance
            PreparedStatement updateFrom = conn.prepareStatement(
                    "UPDATE accounts SET encrypted_balance = ? WHERE id = ?");
            updateFrom.setString(1, newFromEncrypted);
            updateFrom.setInt(2, from.getId());
            int rowsFrom = updateFrom.executeUpdate();

            // Update receiver balance
            PreparedStatement updateTo = conn.prepareStatement(
                    "UPDATE accounts SET encrypted_balance = ? WHERE id = ?");
            updateTo.setString(1, newToEncrypted);
            updateTo.setInt(2, to.getId());
            int rowsTo = updateTo.executeUpdate();

            if (rowsFrom == 0 || rowsTo == 0) {
                conn.rollback();
                return TransferResult.DB_ERROR;
            }

            // Record transaction
            String encAmount = AESUtil.encrypt(String.valueOf(amount), Constants.AES_KEY);
            PreparedStatement insertTx = conn.prepareStatement(
                    "INSERT INTO transactions (from_account_id, to_account_id, " +
                    "encrypted_amount, transaction_type, description) VALUES (?, ?, ?, ?, ?)");
            insertTx.setInt(1, from.getId());
            insertTx.setInt(2, to.getId());
            insertTx.setString(3, encAmount);
            insertTx.setString(4, "TRANSFER");
            insertTx.setString(5, "Transfer from " + fromAccountNumber + " to " + toAccountNumber);
            insertTx.executeUpdate();

            conn.commit();
            return TransferResult.SUCCESS;

        } catch (Exception e) {
            System.err.println("Transfer error: " + e.getMessage());
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (Exception ignored) {}
            return TransferResult.DB_ERROR;
        } finally {
            try { if (conn != null) conn.close(); } catch (Exception ignored) {}
        }
    }

    public List<Transaction> getTransactionHistory(int accountId) {
        return transactionDao.findByAccountId(accountId);
    }
}
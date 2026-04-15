package com.banking.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.banking.security.AESUtil;

public class Constants {
    public static final String DB_URL = "jdbc:sqlite:banking.db";
    public static final int MAX_FAILED_ATTEMPTS = 3;
    public static final String ADMIN_ROLE = "ADMIN";
    public static final String USER_ROLE = "USER";

    public static final String AES_KEY;

    static {
        String keyFilePath = "banking_secret.key";
        String loadedKey;
        try {
            Path path = Paths.get(keyFilePath);
            if (Files.exists(path)) {
                // Load existing key
                loadedKey = new String(Files.readAllBytes(path)).trim();
            } else {
                // Generate once and save
                loadedKey = AESUtil.generateKey();
                Files.write(path, loadedKey.getBytes());
                System.out.println("New AES key generated and saved.");
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load or generate AES key: " + e.getMessage());
        }
        AES_KEY = loadedKey;
    }

    private Constants() {}
}
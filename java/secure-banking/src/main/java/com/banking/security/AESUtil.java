package com.banking.security;

import java.security.Security;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

public class AESUtil {

    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String KEY_ALGORITHM = "AES";
    private static final int KEY_SIZE = 256;

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    // Generate a new AES-256 key (call once, store securely)
    public static String generateKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance(KEY_ALGORITHM, "BC");
        keyGen.init(KEY_SIZE);
        SecretKey key = keyGen.generateKey();
        return Base64.getEncoder().encodeToString(key.getEncoded());
    }

    // Encrypt plaintext — returns Base64(iv:ciphertext)
    public static String encrypt(String plainText, String base64Key) throws Exception {
        SecretKeySpec keySpec = getKeySpec(base64Key);
        Cipher cipher = Cipher.getInstance(ALGORITHM, "BC");
        cipher.init(Cipher.ENCRYPT_MODE, keySpec);
        byte[] iv = cipher.getIV();
        byte[] encrypted = cipher.doFinal(plainText.getBytes("UTF-8"));
        String ivBase64 = Base64.getEncoder().encodeToString(iv);
        String encBase64 = Base64.getEncoder().encodeToString(encrypted);
        return ivBase64 + ":" + encBase64;
    }

    // Decrypt Base64(iv:ciphertext) — returns original plaintext
    public static String decrypt(String encryptedText, String base64Key) throws Exception {
        String[] parts = encryptedText.split(":");
        if (parts.length != 2) throw new IllegalArgumentException("Invalid encrypted format.");
        byte[] iv = Base64.getDecoder().decode(parts[0]);
        byte[] cipherText = Base64.getDecoder().decode(parts[1]);
        SecretKeySpec keySpec = getKeySpec(base64Key);
        Cipher cipher = Cipher.getInstance(ALGORITHM, "BC");
        cipher.init(Cipher.DECRYPT_MODE, keySpec, new IvParameterSpec(iv));
        byte[] decrypted = cipher.doFinal(cipherText);
        return new String(decrypted, "UTF-8");
    }

    private static SecretKeySpec getKeySpec(String base64Key) {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        return new SecretKeySpec(keyBytes, KEY_ALGORITHM);
    }
}
package org.example;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Base64;

public class CryptoManager {

    public String hashPasswordMd5(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при вычислении MD5 хеша", e);
        }
    }

    public boolean verifyPasswordMd5(String rawPassword, String expectedMd5Hash) {
        if (rawPassword == null || expectedMd5Hash == null) return false;
        return hashPasswordMd5(rawPassword).equalsIgnoreCase(expectedMd5Hash);
    }

    private SecretKeySpec generateAesKey(String secretKey) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = sha.digest(secretKey.getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(keyBytes, "AES");
    }

    public String encryptText(String plainText, String secretKey) {
        try {
            SecretKeySpec keySpec = generateAesKey(secretKey);
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при шифровании текста: " + e.getMessage(), e);
        }
    }

    public String decryptText(String encryptedBase64, String secretKey) {
        try {
            SecretKeySpec keySpec = generateAesKey(secretKey);
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            byte[] decodedBytes = Base64.getDecoder().decode(encryptedBase64);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при расшифровке текста (возможно, неверный ключ): " + e.getMessage(), e);
        }
    }

    public boolean encryptFile(String sourceFilePath, String encryptedFilePath, String secretKey) {
        try {
            File source = new File(sourceFilePath);
            if (!source.exists()) {
                System.out.println("Исходный файл не найден: " + sourceFilePath);
                return false;
            }
            String content = Files.readString(source.toPath(), StandardCharsets.UTF_8);
            String encryptedContent = encryptText(content, secretKey);
            Files.writeString(new File(encryptedFilePath).toPath(), encryptedContent, StandardCharsets.UTF_8);
            System.out.println("Файл успешно зашифрован: " + encryptedFilePath);
            return true;
        } catch (Exception e) {
            System.err.println("Ошибка шифрования файла: " + e.getMessage());
            return false;
        }
    }

    public boolean decryptFile(String encryptedFilePath, String decryptedFilePath, String secretKey) {
        try {
            File encryptedFile = new File(encryptedFilePath);
            if (!encryptedFile.exists()) {
                System.out.println("Зашифрованный файл не найден: " + encryptedFilePath);
                return false;
            }
            String encryptedContent = Files.readString(encryptedFile.toPath(), StandardCharsets.UTF_8);
            String decryptedContent = decryptText(encryptedContent, secretKey);
            Files.writeString(new File(decryptedFilePath).toPath(), decryptedContent, StandardCharsets.UTF_8);
            System.out.println("Файл успешно расшифрован: " + decryptedFilePath);
            return true;
        } catch (Exception e) {
            System.err.println("Ошибка расшифровки файла: " + e.getMessage());
            return false;
        }
    }
}

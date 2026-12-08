package com.bubt.bloodbank.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordHasher {

    public static String hashPassword(String plainPassword) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            String saltBase64 = Base64.getEncoder().encodeToString(salt);
            String hashed = sha256(saltBase64 + plainPassword);
            return saltBase64 + ":" + hashed;
        } catch (Exception e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    public static boolean verifyPassword(String plainPassword, String storedPassword) {
        try {
            if (plainPassword == null || storedPassword == null || !storedPassword.contains(":")) {
                return false;
            }
            String[] parts = storedPassword.split(":", 2);
            String saltBase64 = parts[0];
            String storedHash = parts[1];
            String computedHash = sha256(saltBase64 + plainPassword);
            return storedHash.equals(computedHash);
        } catch (Exception e) {
            return false;
        }
    }

    private static String sha256(String input) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : hashBytes) {
            String h = Integer.toHexString(0xff & b);
            if (h.length() == 1) hex.append('0');
            hex.append(h);
        }
        return hex.toString();
    }
}
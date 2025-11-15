package com.urlshortener.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class HashUtils {

    private static final String BASE62_ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

    public static String generateShortCode(String originalUrl) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(originalUrl.getBytes());

            // Convert first few bytes of MD5 to Base62
            long num = 0;
            for (int i = 0; i < 5; i++) { // Take first 5 bytes to keep it relatively short
                num = (num << 8) | (hashBytes[i] & 0xFF);
            }

            return encodeBase62(Math.abs(num)).substring(0, Math.min(7, encodeBase62(Math.abs(num)).length()));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not available", e);
        }
    }

    private static String encodeBase62(long num) {
        if (num == 0) {
            return "0";
        }
        StringBuilder sb = new StringBuilder();
        while (num > 0) {
            sb.insert(0, BASE62_ALPHABET.charAt((int) (num % 62)));
            num /= 62;
        }
        // Pad with '0' if length is less than 7 for consistent short code length
        while (sb.length() < 7) {
            sb.insert(0, "0");
        }
        return sb.toString();
    }
}

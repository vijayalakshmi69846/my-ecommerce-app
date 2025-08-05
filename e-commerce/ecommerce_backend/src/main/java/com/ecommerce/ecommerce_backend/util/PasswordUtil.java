package com.ecommerce.ecommerce_backend.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Utility class for password hashing using salting and peppering.
 * This class is a Spring Component to allow for dependency injection of the pepper.
 */
@Component
public class PasswordUtil {

    // The pepper is now injected from application properties or environment variables.
    @Value("${app.security.pepper}")
    private String pepper;

    /**
     * Generates a secure, random salt for password hashing.
     * @return A Base64 encoded string of the salt.
     */
    public String getSalt() {
        SecureRandom sr = new SecureRandom();
        byte[] salt = new byte[16];
        sr.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Hashes a password using a provided salt and a secret pepper.
     * Note: For production, using a slower algorithm like BCrypt or Argon2 is highly recommended.
     * This method is provided to fix the compilation error while retaining the original logic.
     *
     * @param password The raw password to hash.
     * @param salt The user-specific salt.
     * @return The Base64 encoded hash of the salted and peppered password.
     * @throws Exception if the hashing algorithm is not available.
     */
    public String hashPassword(String password, String salt) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        String salted = password + salt + this.pepper; // Use the injected pepper
        byte[] hash = md.digest(salted.getBytes());
        return Base64.getEncoder().encodeToString(hash);
    }
}
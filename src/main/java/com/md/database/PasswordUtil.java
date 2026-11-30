
package com.md.database;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    public static String generateSalt() {

        byte[] salt = new byte[16];

        new SecureRandom().nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hashPassword(String password,
                                      String salt) {

        PBEKeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            Base64.getDecoder().decode(salt),
            600000,
            256
        );

        try {

            SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
                );

            byte[] hash =
                factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {

            throw new IllegalStateException(
                "Password hashing failed", e
            );

        } finally {

            spec.clearPassword();
        }
    }

    public static boolean verifyPassword(String password,
                                         String salt,
                                         String storedHash) {

        String calculatedHash = hashPassword(password, salt);

        return MessageDigest.isEqual(
            Base64.getDecoder().decode(calculatedHash),
            Base64.getDecoder().decode(storedHash)
        );
    }
}

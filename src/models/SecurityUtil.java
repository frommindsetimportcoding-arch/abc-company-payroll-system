package models;

import org.mindrot.jbcrypt.BCrypt;

public class SecurityUtil
{

    // Hashes a plain-text password with a randomly generated salt using external
    // jBCrypt library
    public static String hashPassword(String plainText)
    {
        if (plainText == null || plainText.isEmpty())
        {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        return BCrypt.hashpw(plainText, BCrypt.gensalt(12));
    }

    // Verifies a plain-text login attempt against a stored BCrypt hash
    public static boolean verifyPassword(String plainText, String storedHash)
    {
        if (plainText == null || storedHash == null || !storedHash.startsWith("$2a$"))
        {
            return false;
        }
        return BCrypt.checkpw(plainText, storedHash);
    }
}

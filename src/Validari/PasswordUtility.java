package Validari;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class PasswordUtility
{
    private static final int SALT_LENGTH = 16;
    public static String hashPassword(String password)
    {
        byte[] salt=generateSalt();
        byte[] hash=hashWithSalt(password,salt);
        String hexSalt=bytesToHex(salt);
        String hexHash=bytesToHex(hash);
        return hexSalt+":"+hexHash;
    }
    private static byte[] generateSalt()
    {
        byte[] salt=new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return salt;
    }
    public static boolean verifyPassword(String password, String storedValue)
    {
        if (storedValue == null || !storedValue.contains(":")) return false;

        String[] parts = storedValue.split(":", 2);
        String hexSalt = parts[0];
        String hexHash = parts[1];

        byte[] salt = hexToBytes(hexSalt);
        byte[] expectedHash = hexToBytes(hexHash);
        byte[] actualHash = hashWithSalt(password, salt);

        if (expectedHash.length != actualHash.length) return false;

        int result = 0;
        for (int i = 0; i < expectedHash.length; i++)
        {
            int xor=expectedHash[i]^actualHash[i];
            result = result | xor;
        }
        return result == 0;
    }
    private static byte[] hashWithSalt(String password, byte[] salt)
    {
        try
        {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            return digest.digest(password.getBytes(StandardCharsets.UTF_8));
        }
        catch (NoSuchAlgorithmException e)
        {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
    private static String bytesToHex(byte[] bytes)
    {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes)
        {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
    private static byte[] hexToBytes(String hex)
    {
        int len = hex.length();
        if (len % 2 != 0) throw new IllegalArgumentException("Invalid hex string length");
        byte[] result = new byte[len / 2];
        for (int i = 0; i < len; i += 2)
        {
            int hi = Character.digit(hex.charAt(i), 16);
            int lo = Character.digit(hex.charAt(i + 1), 16);
            if (hi == -1 || lo == -1) throw new IllegalArgumentException("Invalid hex character");
            result[i / 2] = (byte) ((hi << 4) + lo);
        }
        return result;
    }
}

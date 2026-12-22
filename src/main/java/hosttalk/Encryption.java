package hosttalk;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;
import java.util.*;

// Encrypts and decrypts messages with AES
public class Encryption {

    private final SecretKeySpec key;

    // Takes the key as text, the way it is saved and sent
    public Encryption(String key) {
        this.key = new SecretKeySpec(Base64.getDecoder().decode(key), "AES");
    }

    // Returns a new random key as text
    public static String createKey() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }

    // Encrypts a message before it is sent
    public String encrypt(String text) {
        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] encrypted = cipher.doFinal(text.getBytes());
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    // Turns an encrypted message back into normal text
    public String decrypt(String text) {
        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, key);
            byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(text));
            return new String(decrypted);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return "(could not decrypt)";
        }
    }
}

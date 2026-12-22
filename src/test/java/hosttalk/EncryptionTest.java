package hosttalk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests encrypting and decrypting
class EncryptionTest {

    private final Encryption encryption = new Encryption(Encryption.createKey());

    // Turkish letters should survive too
    @Test
    void decryptReturnsTheOriginalText() {
        String encrypted = encryption.encrypt("Merhaba, nasılsın?");
        assertEquals("Merhaba, nasılsın?", encryption.decrypt(encrypted));
    }

    // The original text is not visible after encrypting
    @Test
    void encryptedTextIsNotReadable() {
        assertFalse(encryption.encrypt("hello").contains("hello"));
    }

    // A message can only be read with its own key
    @Test
    void anotherKeyCannotReadTheMessage() {
        Encryption other = new Encryption(Encryption.createKey());
        assertNotEquals("hello", other.decrypt(encryption.encrypt("hello")));
    }

    // A text that was never encrypted gives a warning
    @Test
    void plainTextCannotBeDecrypted() {
        assertEquals("(could not decrypt)", encryption.decrypt("hello"));
    }
}

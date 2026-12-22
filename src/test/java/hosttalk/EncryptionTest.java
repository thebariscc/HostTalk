package hosttalk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EncryptionTest {

    private final Encryption encryption = new Encryption(Encryption.createKey());

    @Test
    void decryptReturnsTheOriginalText() {
        String encrypted = encryption.encrypt("Merhaba, nasılsın?");
        assertEquals("Merhaba, nasılsın?", encryption.decrypt(encrypted));
    }

    @Test
    void encryptedTextIsNotReadable() {
        assertFalse(encryption.encrypt("hello").contains("hello"));
    }

    @Test
    void anotherKeyCannotReadTheMessage() {
        Encryption other = new Encryption(Encryption.createKey());
        assertNotEquals("hello", other.decrypt(encryption.encrypt("hello")));
    }

    @Test
    void plainTextCannotBeDecrypted() {
        assertEquals("(could not decrypt)", encryption.decrypt("hello"));
    }
}

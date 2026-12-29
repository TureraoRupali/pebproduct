package com.harborline.carelink.smart;

import com.harborline.carelink.config.HarborlineProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class TokenEncryptorTest {

    @Test
    void roundTripDoesNotStorePlaintext() {
        HarborlineProperties properties = new HarborlineProperties();
        properties.setTokenEncryptionKey("MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");
        TokenEncryptor encryptor = new TokenEncryptor(properties);
        byte[] cipher = encryptor.encrypt("access-token-value");
        assertNotEquals("access-token-value", new String(cipher));
        assertEquals("access-token-value", encryptor.decrypt(cipher));
    }
}

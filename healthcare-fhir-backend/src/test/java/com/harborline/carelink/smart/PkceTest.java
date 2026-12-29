package com.harborline.carelink.smart;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PkceTest {

    @Test
    void challengeIsUrlSafeAndDeterministic() {
        String verifier = "harborline-verifier-value-0123456789abcdef";
        String challenge = Pkce.challengeS256(verifier);
        assertEquals(challenge, Pkce.challengeS256(verifier));
        assertFalse(challenge.contains("+"));
        assertFalse(challenge.contains("/"));
        assertFalse(Pkce.verifier().isBlank());
    }
}

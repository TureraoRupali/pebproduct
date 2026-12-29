package com.harborline.carelink.eligibility;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalPayerAdjudicatorTest {

    private final LocalPayerAdjudicator adjudicator = new LocalPayerAdjudicator();

    @Test
    void mriRequiresPriorAuthorization() {
        assertTrue(adjudicator.priorAuthRequired("70551"));
        assertFalse(adjudicator.priorAuthRequired("99213"));
    }

    @Test
    void inactiveCoverageIsDenied() {
        org.junit.jupiter.api.Assertions.assertEquals("denied", adjudicator.priorAuthDecision(false, "70551"));
        org.junit.jupiter.api.Assertions.assertEquals("approved", adjudicator.priorAuthDecision(true, "70551"));
    }
}

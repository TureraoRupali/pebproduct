package com.harborline.carelink.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SmartAuthorizationServiceTest {

    @Test
    void readScopeCannotCreateObservation() {
        authenticate("patient/Observation.rs", "123");
        SmartAuthorizationService service = new SmartAuthorizationService(new CurrentUser());
        assertTrue(service.scopeAllows("Observation", false));
        assertFalse(service.scopeAllows("Observation", true));
        SecurityContextHolder.clearContext();
    }

    @Test
    void patientScopeDoesNotGrantAnotherTypeWrite() {
        authenticate("patient/Patient.rs", "123");
        SmartAuthorizationService service = new SmartAuthorizationService(new CurrentUser());
        assertFalse(service.scopeAllows("MedicationRequest", false));
        SecurityContextHolder.clearContext();
    }

    private void authenticate(String scope, String patient) {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user-1")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .claim("scope", scope)
                .claim("patient", patient)
                .build();
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(
                jwt, List.of(new SimpleGrantedAuthority("ROLE_CLINICIAN")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}

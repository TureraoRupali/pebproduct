package com.harborline.carelink.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CurrentUser {

    public String subject() {
        Jwt jwt = jwt();
        return jwt == null ? null : jwt.getSubject();
    }

    public String displayName() {
        Jwt jwt = jwt();
        if (jwt == null) {
            return null;
        }
        String preferred = jwt.getClaimAsString("preferred_username");
        return preferred == null ? jwt.getSubject() : preferred;
    }

    public Set<String> roles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return Set.of();
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring(5))
                .collect(Collectors.toSet());
    }

    public boolean hasRole(String role) {
        return roles().contains(role);
    }

    public String scope() {
        Jwt jwt = jwt();
        if (jwt == null) {
            return "";
        }
        String scope = jwt.getClaimAsString("scope");
        if (scope != null) {
            return scope;
        }
        Object scp = jwt.getClaim("scp");
        if (scp instanceof Collection<?> collection) {
            return collection.stream().map(Object::toString).collect(Collectors.joining(" "));
        }
        return "";
    }

    public String patientClaim() {
        Jwt jwt = jwt();
        return jwt == null ? null : jwt.getClaimAsString("patient");
    }

    public Jwt jwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken token) {
            return token.getToken();
        }
        return null;
    }
}

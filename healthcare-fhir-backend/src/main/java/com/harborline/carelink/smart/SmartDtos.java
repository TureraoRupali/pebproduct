package com.harborline.carelink.smart;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class SmartDtos {

    private SmartDtos() {
    }

    public record ConnectionRequest(
            @NotBlank String vendor,
            String displayName,
            @NotBlank String issuer,
            @NotBlank String fhirBaseUrl,
            @NotBlank String clientId) {
    }

    public record ConnectionResponse(
            UUID id,
            String vendor,
            String displayName,
            String issuer,
            String fhirBaseUrl,
            String clientId,
            String status) {
        public static ConnectionResponse from(SmartConnection connection) {
            return new ConnectionResponse(
                    connection.getId(),
                    connection.getVendor(),
                    connection.getDisplayName(),
                    connection.getIssuer(),
                    connection.getFhirBaseUrl(),
                    connection.getClientId(),
                    connection.getStatus());
        }
    }

    public record LaunchRequest(@NotNull UUID connectionId, @NotBlank String launchStyle, String launch, String iss) {
    }

    public record LaunchResponse(String authorizationUrl, String state) {
    }

    public record CallbackRequest(@NotBlank String state, @NotBlank String code) {
    }

    public record ImportRequest(@NotNull UUID connectionId, @NotBlank String localPatientId) {
    }

    public record ImportItemDto(String resourceType, String outcome, String diagnostics) {
    }

    public record ImportJobDto(
            UUID id,
            UUID connectionId,
            String localPatientId,
            String remotePatientId,
            String status,
            Instant startedAt,
            Instant finishedAt,
            List<ImportItemDto> items) {
    }

    public record SmartConfiguration(
            String issuer,
            String authorizationEndpoint,
            String tokenEndpoint,
            String jwksUri,
            List<String> scopesSupported,
            List<String> responseTypesSupported,
            List<String> codeChallengeMethodsSupported,
            List<String> capabilities) {
    }
}

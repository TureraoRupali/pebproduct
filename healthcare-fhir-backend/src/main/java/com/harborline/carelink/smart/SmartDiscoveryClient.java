package com.harborline.carelink.smart;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.harborline.carelink.common.ApiException;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class SmartDiscoveryClient {

    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper objectMapper;

    public SmartDiscoveryClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public DiscoveryDocument discover(String fhirBaseUrl) {
        String base = fhirBaseUrl.endsWith("/") ? fhirBaseUrl.substring(0, fhirBaseUrl.length() - 1) : fhirBaseUrl;
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(base + "/.well-known/smart-configuration"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw ApiException.ehrUnavailable("SMART discovery failed");
            }
            JsonNode json = objectMapper.readTree(response.body());
            return new DiscoveryDocument(
                    text(json, "authorization_endpoint"),
                    text(json, "token_endpoint"),
                    json.path("scopes_supported").isArray()
                            ? objectMapper.convertValue(json.get("scopes_supported"), String[].class)
                            : new String[0]);
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.ehrUnavailable("SMART discovery failed");
        }
    }

    private String text(JsonNode json, String field) {
        String value = json.path(field).asText(null);
        if (value == null || value.isBlank()) {
            throw ApiException.ehrUnavailable("SMART discovery document is missing " + field);
        }
        return value;
    }

    public record DiscoveryDocument(String authorizationEndpoint, String tokenEndpoint, String[] scopesSupported) {
    }
}

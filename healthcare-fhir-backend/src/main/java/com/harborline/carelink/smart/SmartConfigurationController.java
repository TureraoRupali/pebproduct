package com.harborline.carelink.smart;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class SmartConfigurationController {

    private final SmartApplicationService service;

    public SmartConfigurationController(SmartApplicationService service) {
        this.service = service;
    }

    @GetMapping("/.well-known/smart-configuration")
    public Map<String, Object> configuration() {
        SmartDtos.SmartConfiguration configuration = service.localConfiguration();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("issuer", configuration.issuer());
        body.put("authorization_endpoint", configuration.authorizationEndpoint());
        body.put("token_endpoint", configuration.tokenEndpoint());
        body.put("jwks_uri", configuration.jwksUri());
        body.put("scopes_supported", configuration.scopesSupported());
        body.put("response_types_supported", configuration.responseTypesSupported());
        body.put("code_challenge_methods_supported", configuration.codeChallengeMethodsSupported());
        body.put("capabilities", configuration.capabilities());
        return body;
    }
}

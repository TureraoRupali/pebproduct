package com.harborline.carelink.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "harborline")
public class HarborlineProperties {

    private String mrnSystem = "https://fhir.harborline.example/identifier/mrn";
    private String npiSystem = "http://hl7.org/fhir/sid/us-npi";
    private String taxIdSystem = "urn:oid:2.16.840.1.113883.4.4";
    private String usCorePackage = "classpath:packages/hl7.fhir.us.core-6.1.0.tgz";
    private String tokenEncryptionKey;
    private String tokenEncryptionKeyId = "local-1";
    private Smart smart = new Smart();
    private Keycloak keycloak = new Keycloak();

    public String getMrnSystem() {
        return mrnSystem;
    }

    public void setMrnSystem(String mrnSystem) {
        this.mrnSystem = mrnSystem;
    }

    public String getNpiSystem() {
        return npiSystem;
    }

    public void setNpiSystem(String npiSystem) {
        this.npiSystem = npiSystem;
    }

    public String getTaxIdSystem() {
        return taxIdSystem;
    }

    public void setTaxIdSystem(String taxIdSystem) {
        this.taxIdSystem = taxIdSystem;
    }

    public String getUsCorePackage() {
        return usCorePackage;
    }

    public void setUsCorePackage(String usCorePackage) {
        this.usCorePackage = usCorePackage;
    }

    public String getTokenEncryptionKey() {
        return tokenEncryptionKey;
    }

    public void setTokenEncryptionKey(String tokenEncryptionKey) {
        this.tokenEncryptionKey = tokenEncryptionKey;
    }

    public String getTokenEncryptionKeyId() {
        return tokenEncryptionKeyId;
    }

    public void setTokenEncryptionKeyId(String tokenEncryptionKeyId) {
        this.tokenEncryptionKeyId = tokenEncryptionKeyId;
    }

    public Smart getSmart() {
        return smart;
    }

    public void setSmart(Smart smart) {
        this.smart = smart;
    }

    public Keycloak getKeycloak() {
        return keycloak;
    }

    public void setKeycloak(Keycloak keycloak) {
        this.keycloak = keycloak;
    }

    public static class Smart {
        private String redirectUri;
        private String clientSecret;
        private Vendor epic = new Vendor();
        private Vendor oracleHealth = new Vendor();

        public String getRedirectUri() {
            return redirectUri;
        }

        public void setRedirectUri(String redirectUri) {
            this.redirectUri = redirectUri;
        }

        public String getClientSecret() {
            return clientSecret;
        }

        public void setClientSecret(String clientSecret) {
            this.clientSecret = clientSecret;
        }

        public Vendor getEpic() {
            return epic;
        }

        public void setEpic(Vendor epic) {
            this.epic = epic;
        }

        public Vendor getOracleHealth() {
            return oracleHealth;
        }

        public void setOracleHealth(Vendor oracleHealth) {
            this.oracleHealth = oracleHealth;
        }
    }

    public static class Vendor {
        private String issuer;
        private String fhirBase;
        private String clientId;

        public String getIssuer() {
            return issuer;
        }

        public void setIssuer(String issuer) {
            this.issuer = issuer;
        }

        public String getFhirBase() {
            return fhirBase;
        }

        public void setFhirBase(String fhirBase) {
            this.fhirBase = fhirBase;
        }

        public String getClientId() {
            return clientId;
        }

        public void setClientId(String clientId) {
            this.clientId = clientId;
        }
    }

    public static class Keycloak {
        private String issuer;
        private String authorizationEndpoint;
        private String tokenEndpoint;
        private String jwksUri;

        public String getIssuer() {
            return issuer;
        }

        public void setIssuer(String issuer) {
            this.issuer = issuer;
        }

        public String getAuthorizationEndpoint() {
            return authorizationEndpoint;
        }

        public void setAuthorizationEndpoint(String authorizationEndpoint) {
            this.authorizationEndpoint = authorizationEndpoint;
        }

        public String getTokenEndpoint() {
            return tokenEndpoint;
        }

        public void setTokenEndpoint(String tokenEndpoint) {
            this.tokenEndpoint = tokenEndpoint;
        }

        public String getJwksUri() {
            return jwksUri;
        }

        public void setJwksUri(String jwksUri) {
            this.jwksUri = jwksUri;
        }
    }
}

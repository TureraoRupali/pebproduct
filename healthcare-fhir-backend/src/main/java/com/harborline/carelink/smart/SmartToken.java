package com.harborline.carelink.smart;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "smart_token", schema = "app")
public class SmartToken {

    @Id
    private UUID id;
    @Column(name = "connection_id", nullable = false, unique = true)
    private UUID connectionId;
    @Column(name = "access_token_cipher", nullable = false)
    private byte[] accessTokenCipher;
    @Column(name = "refresh_token_cipher")
    private byte[] refreshTokenCipher;
    @Column(name = "key_id")
    private String keyId;
    private String scope;
    @Column(name = "patient_context")
    private String patientContext;
    @Column(name = "encounter_context")
    private String encounterContext;
    @Column(name = "fhir_user")
    private String fhirUser;
    @Column(name = "access_expires_at")
    private Instant accessExpiresAt;
    @Column(name = "created_at")
    private Instant createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getConnectionId() { return connectionId; }
    public void setConnectionId(UUID connectionId) { this.connectionId = connectionId; }
    public byte[] getAccessTokenCipher() { return accessTokenCipher; }
    public void setAccessTokenCipher(byte[] accessTokenCipher) { this.accessTokenCipher = accessTokenCipher; }
    public byte[] getRefreshTokenCipher() { return refreshTokenCipher; }
    public void setRefreshTokenCipher(byte[] refreshTokenCipher) { this.refreshTokenCipher = refreshTokenCipher; }
    public String getKeyId() { return keyId; }
    public void setKeyId(String keyId) { this.keyId = keyId; }
    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }
    public String getPatientContext() { return patientContext; }
    public void setPatientContext(String patientContext) { this.patientContext = patientContext; }
    public String getEncounterContext() { return encounterContext; }
    public void setEncounterContext(String encounterContext) { this.encounterContext = encounterContext; }
    public String getFhirUser() { return fhirUser; }
    public void setFhirUser(String fhirUser) { this.fhirUser = fhirUser; }
    public Instant getAccessExpiresAt() { return accessExpiresAt; }
    public void setAccessExpiresAt(Instant accessExpiresAt) { this.accessExpiresAt = accessExpiresAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}

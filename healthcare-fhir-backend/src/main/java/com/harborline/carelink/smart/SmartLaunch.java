package com.harborline.carelink.smart;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "smart_launch", schema = "app")
public class SmartLaunch {

    @Id
    private String state;
    @Column(name = "connection_id")
    private UUID connectionId;
    @Column(name = "code_verifier")
    private String codeVerifier;
    @Column(name = "launch_style")
    private String launchStyle;
    @Column(name = "launch_id")
    private String launchId;
    @Column(name = "created_at")
    private Instant createdAt;

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public UUID getConnectionId() { return connectionId; }
    public void setConnectionId(UUID connectionId) { this.connectionId = connectionId; }
    public String getCodeVerifier() { return codeVerifier; }
    public void setCodeVerifier(String codeVerifier) { this.codeVerifier = codeVerifier; }
    public String getLaunchStyle() { return launchStyle; }
    public void setLaunchStyle(String launchStyle) { this.launchStyle = launchStyle; }
    public String getLaunchId() { return launchId; }
    public void setLaunchId(String launchId) { this.launchId = launchId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}

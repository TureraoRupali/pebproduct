package com.harborline.carelink.smart;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "import_job", schema = "app")
public class ImportJob {

    @Id
    private UUID id;
    @Column(name = "connection_id")
    private UUID connectionId;
    @Column(name = "local_patient_id")
    private String localPatientId;
    @Column(name = "remote_patient_id")
    private String remotePatientId;
    private String status;
    @Column(name = "started_at")
    private Instant startedAt;
    @Column(name = "finished_at")
    private Instant finishedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getConnectionId() { return connectionId; }
    public void setConnectionId(UUID connectionId) { this.connectionId = connectionId; }
    public String getLocalPatientId() { return localPatientId; }
    public void setLocalPatientId(String localPatientId) { this.localPatientId = localPatientId; }
    public String getRemotePatientId() { return remotePatientId; }
    public void setRemotePatientId(String remotePatientId) { this.remotePatientId = remotePatientId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }
}

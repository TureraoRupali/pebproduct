CREATE SCHEMA IF NOT EXISTS app;
CREATE SCHEMA IF NOT EXISTS fhir;

CREATE TABLE app.app_user (
    id              UUID PRIMARY KEY,
    keycloak_sub    VARCHAR(128) NOT NULL UNIQUE,
    display_name    VARCHAR(256),
    created_at      TIMESTAMPTZ NOT NULL
);

CREATE TABLE app.audit_event (
    id              UUID PRIMARY KEY,
    actor_id        UUID REFERENCES app.app_user (id),
    actor_sub       VARCHAR(128),
    action          VARCHAR(32) NOT NULL,
    resource_type   VARCHAR(64),
    resource_id     VARCHAR(64),
    outcome         VARCHAR(32) NOT NULL,
    correlation_id  VARCHAR(64),
    occurred_at     TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_audit_occurred ON app.audit_event (occurred_at DESC);
CREATE INDEX idx_audit_actor_occurred ON app.audit_event (actor_id, occurred_at DESC);
CREATE INDEX idx_audit_resource ON app.audit_event (resource_type, resource_id);

CREATE TABLE app.smart_connection (
    id              UUID PRIMARY KEY,
    owner_id        UUID REFERENCES app.app_user (id),
    vendor          VARCHAR(32) NOT NULL,
    display_name    VARCHAR(256),
    issuer          VARCHAR(512) NOT NULL,
    fhir_base_url   VARCHAR(512) NOT NULL,
    client_id       VARCHAR(256) NOT NULL,
    status          VARCHAR(32) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL
);

CREATE TABLE app.smart_token (
    id                      UUID PRIMARY KEY,
    connection_id           UUID NOT NULL UNIQUE REFERENCES app.smart_connection (id),
    access_token_cipher     BYTEA NOT NULL,
    refresh_token_cipher    BYTEA,
    key_id                  VARCHAR(64) NOT NULL,
    scope                   VARCHAR(2048),
    patient_context         VARCHAR(128),
    encounter_context       VARCHAR(128),
    fhir_user               VARCHAR(256),
    access_expires_at       TIMESTAMPTZ,
    created_at              TIMESTAMPTZ NOT NULL
);

CREATE TABLE app.smart_launch (
    state               VARCHAR(128) PRIMARY KEY,
    connection_id       UUID NOT NULL REFERENCES app.smart_connection (id),
    code_verifier       VARCHAR(128) NOT NULL,
    launch_style        VARCHAR(32) NOT NULL,
    launch_id           VARCHAR(256),
    created_at          TIMESTAMPTZ NOT NULL
);

CREATE TABLE app.import_job (
    id                  UUID PRIMARY KEY,
    connection_id       UUID NOT NULL REFERENCES app.smart_connection (id),
    local_patient_id    VARCHAR(64),
    remote_patient_id   VARCHAR(64),
    status              VARCHAR(32) NOT NULL,
    started_at          TIMESTAMPTZ NOT NULL,
    finished_at         TIMESTAMPTZ
);

CREATE INDEX idx_import_job_connection ON app.import_job (connection_id, started_at DESC);

CREATE TABLE app.import_job_item (
    id              UUID PRIMARY KEY,
    job_id          UUID NOT NULL REFERENCES app.import_job (id),
    resource_type   VARCHAR(64) NOT NULL,
    outcome         VARCHAR(32) NOT NULL,
    diagnostics     VARCHAR(1024)
);

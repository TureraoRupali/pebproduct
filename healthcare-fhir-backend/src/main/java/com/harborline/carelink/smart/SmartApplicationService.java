package com.harborline.carelink.smart;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import ca.uhn.fhir.rest.client.interceptor.BearerTokenAuthInterceptor;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.harborline.carelink.audit.AppUser;
import com.harborline.carelink.audit.AppUserRepository;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiException;
import com.harborline.carelink.config.HarborlineProperties;
import com.harborline.carelink.fhir.FhirStore;
import com.harborline.carelink.security.CurrentUser;
import com.harborline.carelink.security.SmartAuthorizationService;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Provenance;
import org.hl7.fhir.r4.model.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class SmartApplicationService {

    private static final List<String> REQUESTED_SCOPES = List.of(
            "launch/patient", "openid", "fhirUser", "offline_access",
            "patient/Patient.rs", "patient/Observation.rs", "patient/Condition.rs",
            "patient/MedicationRequest.rs", "patient/AllergyIntolerance.rs",
            "patient/Encounter.rs", "patient/DiagnosticReport.rs",
            "patient/Procedure.rs", "patient/Appointment.rs");

    private static final List<String> IMPORT_TYPES = List.of(
            "Condition", "AllergyIntolerance", "MedicationRequest", "Observation",
            "Encounter", "DiagnosticReport", "Procedure");

    private final SmartConnectionRepository connectionRepository;
    private final SmartTokenRepository tokenRepository;
    private final SmartLaunchRepository launchRepository;
    private final ImportJobRepository importJobRepository;
    private final ImportJobItemRepository importJobItemRepository;
    private final AppUserRepository appUserRepository;
    private final SmartDiscoveryClient discoveryClient;
    private final TokenEncryptor tokenEncryptor;
    private final HarborlineProperties properties;
    private final CurrentUser currentUser;
    private final AuditService auditService;
    private final FhirStore fhirStore;
    private final FhirContext fhirContext;
    private final SmartAuthorizationService authorizationService;
    private final Clock clock;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public SmartApplicationService(
            SmartConnectionRepository connectionRepository,
            SmartTokenRepository tokenRepository,
            SmartLaunchRepository launchRepository,
            ImportJobRepository importJobRepository,
            ImportJobItemRepository importJobItemRepository,
            AppUserRepository appUserRepository,
            SmartDiscoveryClient discoveryClient,
            TokenEncryptor tokenEncryptor,
            HarborlineProperties properties,
            CurrentUser currentUser,
            AuditService auditService,
            FhirStore fhirStore,
            FhirContext fhirContext,
            SmartAuthorizationService authorizationService,
            Clock clock,
            ObjectMapper objectMapper) {
        this.connectionRepository = connectionRepository;
        this.tokenRepository = tokenRepository;
        this.launchRepository = launchRepository;
        this.importJobRepository = importJobRepository;
        this.importJobItemRepository = importJobItemRepository;
        this.appUserRepository = appUserRepository;
        this.discoveryClient = discoveryClient;
        this.tokenEncryptor = tokenEncryptor;
        this.properties = properties;
        this.currentUser = currentUser;
        this.auditService = auditService;
        this.fhirStore = fhirStore;
        this.fhirContext = fhirContext;
        this.authorizationService = authorizationService;
        this.clock = clock;
        this.objectMapper = objectMapper;
    }

    public List<SmartDtos.ConnectionResponse> listConnections() {
        AppUser owner = requireOwner();
        return connectionRepository.findByOwnerId(owner.getId()).stream().map(SmartDtos.ConnectionResponse::from).toList();
    }

    @Transactional
    public SmartDtos.ConnectionResponse createConnection(SmartDtos.ConnectionRequest request) {
        AppUser owner = requireOwner();
        SmartConnection connection = new SmartConnection();
        connection.setId(UUID.randomUUID());
        connection.setOwnerId(owner.getId());
        connection.setVendor(normalizeVendor(request.vendor()));
        connection.setDisplayName(request.displayName());
        connection.setIssuer(request.issuer());
        connection.setFhirBaseUrl(request.fhirBaseUrl());
        connection.setClientId(request.clientId());
        connection.setStatus("REGISTERED");
        connection.setCreatedAt(clock.instant());
        return SmartDtos.ConnectionResponse.from(connectionRepository.save(connection));
    }

    @Transactional
    public SmartDtos.LaunchResponse startLaunch(SmartDtos.LaunchRequest request) {
        SmartConnection connection = connectionRepository.findById(request.connectionId())
                .orElseThrow(() -> ApiException.notFound("Connection was not found"));
        SmartDiscoveryClient.DiscoveryDocument discovery = discoveryClient.discover(connection.getFhirBaseUrl());
        String verifier = Pkce.verifier();
        String state = UUID.randomUUID().toString();
        SmartLaunch launch = new SmartLaunch();
        launch.setState(state);
        launch.setConnectionId(connection.getId());
        launch.setCodeVerifier(verifier);
        launch.setLaunchStyle(request.launchStyle());
        launch.setLaunchId(request.launch());
        launch.setCreatedAt(clock.instant());
        launchRepository.save(launch);

        String scopes = intersectScopes(discovery.scopesSupported());
        StringBuilder url = new StringBuilder(discovery.authorizationEndpoint());
        url.append(discovery.authorizationEndpoint().contains("?") ? "&" : "?");
        url.append("response_type=code");
        url.append("&client_id=").append(enc(connection.getClientId()));
        url.append("&redirect_uri=").append(enc(properties.getSmart().getRedirectUri()));
        url.append("&scope=").append(enc(scopes));
        url.append("&state=").append(enc(state));
        url.append("&aud=").append(enc(connection.getFhirBaseUrl()));
        url.append("&code_challenge=").append(enc(Pkce.challengeS256(verifier)));
        url.append("&code_challenge_method=S256");
        if ("ehr".equalsIgnoreCase(request.launchStyle()) && request.launch() != null) {
            url.append("&launch=").append(enc(request.launch()));
        }
        return new SmartDtos.LaunchResponse(url.toString(), state);
    }

    @Transactional
    public void callback(SmartDtos.CallbackRequest request) {
        SmartLaunch launch = launchRepository.findById(request.state())
                .orElseThrow(() -> ApiException.badRequest("Unknown launch state"));
        SmartConnection connection = connectionRepository.findById(launch.getConnectionId())
                .orElseThrow(() -> ApiException.notFound("Connection was not found"));
        SmartDiscoveryClient.DiscoveryDocument discovery = discoveryClient.discover(connection.getFhirBaseUrl());
        try {
            String body = "grant_type=authorization_code"
                    + "&code=" + enc(request.code())
                    + "&redirect_uri=" + enc(properties.getSmart().getRedirectUri())
                    + "&client_id=" + enc(connection.getClientId())
                    + "&code_verifier=" + enc(launch.getCodeVerifier());
            HttpRequest tokenRequest = HttpRequest.newBuilder(URI.create(discovery.tokenEndpoint()))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = httpClient.send(tokenRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw ApiException.ehrUnavailable("SMART token exchange failed");
            }
            JsonNode json = objectMapper.readTree(response.body());
            persistToken(connection, json);
            connection.setStatus("CONNECTED");
            connectionRepository.save(connection);
            launchRepository.delete(launch);
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.ehrUnavailable("SMART token exchange failed");
        }
    }

    @Transactional
    public SmartDtos.ImportJobDto importChart(SmartDtos.ImportRequest request) {
        SmartConnection connection = connectionRepository.findById(request.connectionId())
                .orElseThrow(() -> ApiException.notFound("Connection was not found"));
        SmartToken token = tokenRepository.findByConnectionId(connection.getId())
                .orElseThrow(() -> ApiException.badRequest("Connection has no token"));
        refreshIfNeeded(connection, token);
        Patient local = fhirStore.read(Patient.class, request.localPatientId());
        String remotePatientId = token.getPatientContext();
        if (remotePatientId == null || remotePatientId.isBlank()) {
            throw ApiException.badRequest("Launch context has no patient");
        }

        ImportJob job = new ImportJob();
        job.setId(UUID.randomUUID());
        job.setConnectionId(connection.getId());
        job.setLocalPatientId(local.getIdElement().getIdPart());
        job.setRemotePatientId(remotePatientId);
        job.setStatus("RUNNING");
        job.setStartedAt(clock.instant());
        importJobRepository.save(job);

        IGenericClient client = fhirContext.newRestfulGenericClient(connection.getFhirBaseUrl());
        client.registerInterceptor(new BearerTokenAuthInterceptor(tokenEncryptor.decrypt(token.getAccessTokenCipher())));

        Patient remote = client.read().resource(Patient.class).withId(remotePatientId).execute();
        if (!remotePatientId.equals(remote.getIdElement().getIdPart())) {
            job.setStatus("FAILED");
            job.setFinishedAt(clock.instant());
            importJobRepository.save(job);
            throw ApiException.ehrUnavailable("EHR patient id does not match launch context");
        }

        for (String type : IMPORT_TYPES) {
            ImportJobItem item = new ImportJobItem();
            item.setId(UUID.randomUUID());
            item.setJobId(job.getId());
            item.setResourceType(type);
            if (!scopeGranted(token.getScope(), type)) {
                item.setOutcome("SKIPPED");
                item.setDiagnostics("scope not granted");
                importJobItemRepository.save(item);
                continue;
            }
            try {
                Bundle search = client.search().forResource(type)
                        .where(new ca.uhn.fhir.rest.gclient.ReferenceClientParam("patient").hasId(remotePatientId))
                        .returnBundle(Bundle.class)
                        .execute();
                Bundle transaction = new Bundle();
                transaction.setType(Bundle.BundleType.TRANSACTION);
                List<String> importedIds = new ArrayList<>();
                for (Bundle.BundleEntryComponent entry : search.getEntry()) {
                    Resource resource = (Resource) entry.getResource();
                    if (resource == null) {
                        continue;
                    }
                    resource.getMeta().setSource(connection.getFhirBaseUrl() + "/" + type + "/" + resource.getIdElement().getIdPart());
                    rewritePatient(resource, local.getIdElement().getIdPart());
                    resource.setId((String) null);
                    Bundle.BundleEntryComponent tx = transaction.addEntry();
                    tx.setResource(resource);
                    tx.getRequest().setMethod(Bundle.HTTPVerb.POST).setUrl(type);
                }
                if (!transaction.getEntry().isEmpty()) {
                    Bundle response = fhirStore.transaction(transaction);
                    for (Bundle.BundleEntryComponent entry : response.getEntry()) {
                        if (entry.getResponse() != null && entry.getResponse().getLocation() != null) {
                            importedIds.add(entry.getResponse().getLocation());
                        }
                    }
                    writeProvenance(importedIds, connection.getFhirBaseUrl());
                }
                item.setOutcome("IMPORTED");
                item.setDiagnostics("count=" + transaction.getEntry().size());
            } catch (Exception ex) {
                item.setOutcome("FAILED");
                item.setDiagnostics("import failed");
            }
            importJobItemRepository.save(item);
        }
        job.setStatus("COMPLETED");
        job.setFinishedAt(clock.instant());
        importJobRepository.save(job);
        auditService.record("SMART_IMPORT", "Patient", local.getIdElement().getIdPart(), "SUCCESS");
        return toDto(job);
    }

    public SmartDtos.ImportJobDto getJob(UUID id) {
        ImportJob job = importJobRepository.findById(id).orElseThrow(() -> ApiException.notFound("Import job was not found"));
        return toDto(job);
    }

    public SmartDtos.SmartConfiguration localConfiguration() {
        HarborlineProperties.Keycloak keycloak = properties.getKeycloak();
        List<String> scopes = new ArrayList<>();
        scopes.addAll(List.of("openid", "fhirUser", "launch", "launch/patient"));
        for (String type : List.of("Patient", "Observation", "Condition", "MedicationRequest", "AllergyIntolerance",
                "Encounter", "DiagnosticReport", "Procedure", "Appointment")) {
            scopes.add("patient/" + type + ".rs");
            scopes.add("user/" + type + ".rs");
            scopes.add("user/" + type + ".cruds");
        }
        return new SmartDtos.SmartConfiguration(
                keycloak.getIssuer(),
                keycloak.getAuthorizationEndpoint(),
                keycloak.getTokenEndpoint(),
                keycloak.getJwksUri(),
                scopes,
                List.of("code"),
                List.of("S256"),
                List.of("launch-standalone", "client-public", "permission-patient", "permission-user", "sso-openid-connect"));
    }

    private SmartDtos.ImportJobDto toDto(ImportJob job) {
        List<SmartDtos.ImportItemDto> items = importJobItemRepository.findByJobId(job.getId()).stream()
                .map(item -> new SmartDtos.ImportItemDto(item.getResourceType(), item.getOutcome(), item.getDiagnostics()))
                .toList();
        return new SmartDtos.ImportJobDto(
                job.getId(), job.getConnectionId(), job.getLocalPatientId(), job.getRemotePatientId(),
                job.getStatus(), job.getStartedAt(), job.getFinishedAt(), items);
    }

    private void persistToken(SmartConnection connection, JsonNode json) {
        SmartToken token = tokenRepository.findByConnectionId(connection.getId()).orElseGet(SmartToken::new);
        if (token.getId() == null) {
            token.setId(UUID.randomUUID());
            token.setConnectionId(connection.getId());
            token.setCreatedAt(clock.instant());
        }
        token.setAccessTokenCipher(tokenEncryptor.encrypt(json.path("access_token").asText()));
        if (json.hasNonNull("refresh_token")) {
            token.setRefreshTokenCipher(tokenEncryptor.encrypt(json.get("refresh_token").asText()));
        }
        token.setKeyId(properties.getTokenEncryptionKeyId());
        token.setScope(json.path("scope").asText(null));
        token.setPatientContext(json.path("patient").asText(null));
        token.setEncounterContext(json.path("encounter").asText(null));
        token.setFhirUser(json.path("fhirUser").asText(json.path("id_token").asText(null)));
        int expires = json.path("expires_in").asInt(300);
        token.setAccessExpiresAt(clock.instant().plusSeconds(expires));
        tokenRepository.save(token);
    }

    private void refreshIfNeeded(SmartConnection connection, SmartToken token) {
        if (token.getAccessExpiresAt() != null && token.getAccessExpiresAt().isAfter(clock.instant().plusSeconds(30))) {
            return;
        }
        if (token.getRefreshTokenCipher() == null) {
            connection.setStatus("EXPIRED");
            connectionRepository.save(connection);
            throw ApiException.ehrUnavailable("SMART access token expired");
        }
        SmartDiscoveryClient.DiscoveryDocument discovery = discoveryClient.discover(connection.getFhirBaseUrl());
        try {
            String body = "grant_type=refresh_token"
                    + "&refresh_token=" + enc(tokenEncryptor.decrypt(token.getRefreshTokenCipher()))
                    + "&client_id=" + enc(connection.getClientId());
            HttpResponse<String> response = httpClient.send(
                    HttpRequest.newBuilder(URI.create(discovery.tokenEndpoint()))
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .POST(HttpRequest.BodyPublishers.ofString(body))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw ApiException.ehrUnavailable("SMART token refresh failed");
            }
            persistToken(connection, objectMapper.readTree(response.body()));
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.ehrUnavailable("SMART token refresh failed");
        }
    }

    private void rewritePatient(Resource resource, String localPatientId) {
        String ref = "Patient/" + localPatientId;
        switch (resource) {
            case org.hl7.fhir.r4.model.Observation observation -> observation.getSubject().setReference(ref);
            case org.hl7.fhir.r4.model.Condition condition -> condition.getSubject().setReference(ref);
            case org.hl7.fhir.r4.model.MedicationRequest request -> request.getSubject().setReference(ref);
            case org.hl7.fhir.r4.model.AllergyIntolerance allergy -> allergy.getPatient().setReference(ref);
            case org.hl7.fhir.r4.model.Encounter encounter -> encounter.getSubject().setReference(ref);
            case org.hl7.fhir.r4.model.DiagnosticReport report -> report.getSubject().setReference(ref);
            case org.hl7.fhir.r4.model.Procedure procedure -> procedure.getSubject().setReference(ref);
            default -> {
            }
        }
    }

    private void writeProvenance(List<String> locations, String sourceBase) {
        for (String location : locations) {
            Provenance provenance = new Provenance();
            provenance.addTarget().setReference(location.replaceAll("/_history/.*", ""));
            provenance.setRecorded(java.util.Date.from(clock.instant()));
            provenance.addAgent().getWho().setDisplay("Harborline SMART import");
            provenance.addEntity().setRole(Provenance.ProvenanceEntityRole.SOURCE).getWhat().setReference(sourceBase);
            fhirStore.dao(Provenance.class).create(provenance, fhirStore.request());
        }
    }

    private boolean scopeGranted(String scope, String type) {
        if (scope == null) {
            return false;
        }
        return Arrays.stream(scope.split(" "))
                .anyMatch(value -> value.contains("/" + type + ".") || value.contains("/*.") || value.contains("/" + type + ".rs"));
    }

    private String intersectScopes(String[] advertised) {
        Set<String> available = advertised == null ? Set.of() : Set.of(advertised);
        LinkedHashSet<String> selected = new LinkedHashSet<>();
        for (String scope : REQUESTED_SCOPES) {
            if (available.isEmpty() || available.contains(scope) || scope.equals("offline_access") || scope.equals("openid")) {
                selected.add(scope);
            }
        }
        return String.join(" ", selected);
    }

    private String normalizeVendor(String vendor) {
        return switch (vendor) {
            case "epic", "oracle-health", "generic-smart" -> vendor;
            default -> throw ApiException.badRequest("vendor must be epic, oracle-health, or generic-smart");
        };
    }

    private AppUser requireOwner() {
        String subject = currentUser.subject();
        return appUserRepository.findByKeycloakSub(subject).orElseGet(() -> {
            AppUser user = new AppUser();
            user.setId(UUID.randomUUID());
            user.setKeycloakSub(subject);
            user.setDisplayName(currentUser.displayName());
            user.setCreatedAt(clock.instant());
            return appUserRepository.save(user);
        });
    }

    private String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}

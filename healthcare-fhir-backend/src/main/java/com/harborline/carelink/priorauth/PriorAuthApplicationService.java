package com.harborline.carelink.priorauth;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.coverage.CoverageApplicationService;
import com.harborline.carelink.eligibility.LocalPayerAdjudicator;
import com.harborline.carelink.fhir.FhirMappingSupport;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.Claim;
import org.hl7.fhir.r4.model.ClaimResponse;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coverage;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Service
public class PriorAuthApplicationService {

    private final FhirStore store;
    private final CoverageApplicationService coverageService;
    private final LocalPayerAdjudicator adjudicator;
    private final AuditService auditService;

    public PriorAuthApplicationService(
            FhirStore store,
            CoverageApplicationService coverageService,
            LocalPayerAdjudicator adjudicator,
            AuditService auditService) {
        this.store = store;
        this.coverageService = coverageService;
        this.adjudicator = adjudicator;
        this.auditService = auditService;
    }

    public PriorAuthDto submit(PriorAuthRequest request) {
        store.requireReference("Patient", request.patientId(), "Claim.patient");
        if (request.encounterId() != null && !request.encounterId().isBlank()) {
            store.requireReference("Encounter", request.encounterId(), "Claim.item.encounter");
        }
        Coverage coverage = resolveCoverage(request);
        boolean active = coverage != null && coverage.getStatus() == Coverage.CoverageStatus.ACTIVE;
        boolean required = adjudicator.priorAuthRequired(request.serviceCode());
        String decision = adjudicator.priorAuthDecision(active, request.serviceCode());

        Claim claim = new Claim();
        claim.setStatus(Claim.ClaimStatus.ACTIVE);
        claim.setType(new CodeableConcept().addCoding(new org.hl7.fhir.r4.model.Coding(
                "http://terminology.hl7.org/CodeSystem/claim-type", "professional", "Professional")));
        claim.setUse(Claim.Use.PREAUTHORIZATION);
        claim.setPatient(FhirMappingSupport.ref("Patient", request.patientId()));
        claim.setCreated(new Date());
        claim.setProvider(request.practitionerId() == null
                ? new org.hl7.fhir.r4.model.Reference().setDisplay("Harborline Care Link")
                : FhirMappingSupport.ref("Practitioner", request.practitionerId()));
        claim.setPriority(new CodeableConcept().addCoding(new org.hl7.fhir.r4.model.Coding(
                "http://terminology.hl7.org/CodeSystem/processpriority", "normal", "Normal")));
        if (coverage != null) {
            claim.addInsurance()
                    .setSequence(1)
                    .setFocal(true)
                    .setCoverage(FhirMappingSupport.ref("Coverage", coverage.getIdElement().getIdPart()));
            claim.setInsurer(coverage.getPayor().isEmpty() ? null : coverage.getPayorFirstRep());
        } else {
            claim.addInsurance().setSequence(1).setFocal(true)
                    .setCoverage(new org.hl7.fhir.r4.model.Reference().setDisplay("No coverage"));
        }
        Claim.ItemComponent item = claim.addItem()
                .setSequence(1)
                .setProductOrService(new CodeableConcept()
                        .addCoding(new org.hl7.fhir.r4.model.Coding("http://www.ama-assn.org/go/cpt", request.serviceCode(), request.serviceDisplay()))
                        .setText(request.serviceDisplay()));
        if (request.encounterId() != null && !request.encounterId().isBlank()) {
            item.addEncounter(FhirMappingSupport.ref("Encounter", request.encounterId()));
        }
        Claim savedClaim = store.create(claim);

        ClaimResponse response = new ClaimResponse();
        response.setStatus(ClaimResponse.ClaimResponseStatus.ACTIVE);
        response.setType(claim.getType());
        response.setUse(ClaimResponse.Use.PREAUTHORIZATION);
        response.setPatient(claim.getPatient());
        response.setCreated(new Date());
        response.setInsurer(claim.getInsurer() == null
                ? new org.hl7.fhir.r4.model.Reference().setDisplay("Harborline Local Payer")
                : claim.getInsurer());
        response.setRequest(FhirMappingSupport.ref("Claim", savedClaim.getIdElement().getIdPart()));
        response.setOutcome(active ? ClaimResponse.RemittanceOutcome.COMPLETE : ClaimResponse.RemittanceOutcome.ERROR);
        response.setDisposition(disposition(active, required, decision, request.serviceDisplay()));
        response.setPreAuthRef("PA-" + savedClaim.getIdElement().getIdPart());
        ClaimResponse savedResponse = store.create(response);
        auditService.record("WRITE", "ClaimResponse", savedResponse.getIdElement().getIdPart(), "SUCCESS");

        return new PriorAuthDto(
                savedClaim.getIdElement().getIdPart(),
                savedResponse.getIdElement().getIdPart(),
                request.patientId(),
                coverage == null ? null : coverage.getIdElement().getIdPart(),
                request.serviceCode(),
                request.serviceDisplay(),
                required,
                decision,
                savedResponse.getDisposition());
    }

    public ApiResponse<List<PriorAuthDto>> search(String patient, Integer page, Integer size) {
        PageQuery query = PageQuery.of(page, size, List.of(), Set.of("_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addReference(map, "patient", patient);
        FhirStore.SearchPage<ClaimResponse> result = store.search(ClaimResponse.class, map, query);
        List<PriorAuthDto> data = result.data().stream()
                .filter(response -> response.getUse() == ClaimResponse.Use.PREAUTHORIZATION)
                .map(this::toDto)
                .toList();
        return ApiResponse.page(data, result.meta());
    }

    private Coverage resolveCoverage(PriorAuthRequest request) {
        if (request.coverageId() != null && !request.coverageId().isBlank()) {
            return store.read(Coverage.class, request.coverageId());
        }
        List<Coverage> active = coverageService.activeForPatient(request.patientId());
        return active.isEmpty() ? null : active.getFirst();
    }

    private PriorAuthDto toDto(ClaimResponse response) {
        return new PriorAuthDto(
                FhirMappingSupport.idOf(response.getRequest()),
                response.getIdElement().getIdPart(),
                FhirMappingSupport.idOf(response.getPatient()),
                null,
                null,
                null,
                true,
                response.getOutcome() == null ? null : response.getOutcome().toCode(),
                response.getDisposition());
    }

    private String disposition(boolean active, boolean required, String decision, String service) {
        if (!active) {
            return "Local payer simulation: prior authorization denied because coverage is not active.";
        }
        if (!required) {
            return "Local payer simulation: " + service + " does not require prior authorization.";
        }
        return "Local payer simulation: prior authorization " + decision + " for " + service + ".";
    }
}

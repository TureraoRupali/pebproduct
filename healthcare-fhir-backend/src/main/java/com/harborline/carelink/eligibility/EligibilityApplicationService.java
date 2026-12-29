package com.harborline.carelink.eligibility;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.coverage.CoverageApplicationService;
import com.harborline.carelink.coverage.CoverageMapper;
import com.harborline.carelink.fhir.FhirMappingSupport;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coverage;
import org.hl7.fhir.r4.model.CoverageEligibilityRequest;
import org.hl7.fhir.r4.model.CoverageEligibilityResponse;
import org.hl7.fhir.r4.model.Enumerations;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Service
public class EligibilityApplicationService {

    private final FhirStore store;
    private final CoverageApplicationService coverageService;
    private final CoverageMapper coverageMapper;
    private final LocalPayerAdjudicator adjudicator;
    private final AuditService auditService;

    public EligibilityApplicationService(
            FhirStore store,
            CoverageApplicationService coverageService,
            CoverageMapper coverageMapper,
            LocalPayerAdjudicator adjudicator,
            AuditService auditService) {
        this.store = store;
        this.coverageService = coverageService;
        this.coverageMapper = coverageMapper;
        this.adjudicator = adjudicator;
        this.auditService = auditService;
    }

    public EligibilityResultDto check(EligibilityCheckRequest request) {
        store.requireReference("Patient", request.patientId(), "CoverageEligibilityRequest.patient");
        Coverage coverage = resolveCoverage(request);
        boolean inforce = coverage != null && coverage.getStatus() == Coverage.CoverageStatus.ACTIVE;

        CoverageEligibilityRequest eligibilityRequest = new CoverageEligibilityRequest();
        eligibilityRequest.setStatus(CoverageEligibilityRequest.EligibilityRequestStatus.ACTIVE);
        eligibilityRequest.addPurpose(CoverageEligibilityRequest.EligibilityRequestPurpose.BENEFITS);
        eligibilityRequest.addPurpose(CoverageEligibilityRequest.EligibilityRequestPurpose.VALIDATION);
        eligibilityRequest.setPatient(FhirMappingSupport.ref("Patient", request.patientId()));
        eligibilityRequest.setCreated(new Date());
        eligibilityRequest.setInsurer(coverage == null || coverage.getPayor().isEmpty()
                ? new org.hl7.fhir.r4.model.Reference().setDisplay("Harborline Local Payer")
                : coverage.getPayorFirstRep());
        if (coverage != null) {
            eligibilityRequest.addInsurance().setCoverage(FhirMappingSupport.ref("Coverage", coverage.getIdElement().getIdPart())).setFocal(true);
        }
        CoverageEligibilityRequest savedRequest = store.create(eligibilityRequest);

        CoverageEligibilityResponse response = new CoverageEligibilityResponse();
        response.setStatus(CoverageEligibilityResponse.EligibilityResponseStatus.ACTIVE);
        response.addPurpose(CoverageEligibilityResponse.EligibilityResponsePurpose.BENEFITS);
        response.setPatient(FhirMappingSupport.ref("Patient", request.patientId()));
        response.setCreated(new Date());
        response.setRequest(FhirMappingSupport.ref("CoverageEligibilityRequest", savedRequest.getIdElement().getIdPart()));
        response.setOutcome(Enumerations.RemittanceOutcome.COMPLETE);
        response.setInsurer(eligibilityRequest.getInsurer());
        response.setDisposition(inforce
                ? "Local payer simulation: coverage is active."
                : "Local payer simulation: no active coverage was found.");
        if (coverage != null) {
            CoverageEligibilityResponse.InsuranceComponent insurance = response.addInsurance()
                    .setCoverage(FhirMappingSupport.ref("Coverage", coverage.getIdElement().getIdPart()))
                    .setInforce(inforce);
            for (EligibilityResultDto.BenefitDto benefit : adjudicator.benefits(inforce)) {
                insurance.addItem()
                        .setCategory(new CodeableConcept().setText(benefit.category()))
                        .addBenefit()
                        .setType(new CodeableConcept().setText(benefit.benefit()))
                        .setAllowed(new org.hl7.fhir.r4.model.StringType(benefit.value()));
            }
        }
        CoverageEligibilityResponse savedResponse = store.create(response);
        auditService.record("WRITE", "CoverageEligibilityResponse", savedResponse.getIdElement().getIdPart(), "SUCCESS");

        var coverageDto = coverage == null ? null : coverageMapper.toDto(coverage);
        return new EligibilityResultDto(
                savedRequest.getIdElement().getIdPart(),
                savedResponse.getIdElement().getIdPart(),
                request.patientId(),
                coverage == null ? null : coverage.getIdElement().getIdPart(),
                "complete",
                inforce,
                coverageDto == null ? null : coverageDto.payerName(),
                coverageDto == null ? null : coverageDto.memberId(),
                coverageDto == null ? null : adjudicator.planName(coverageDto),
                Arrays.asList(adjudicator.benefits(inforce)),
                savedResponse.getDisposition());
    }

    public ApiResponse<List<EligibilityResultDto>> search(String patient, Integer page, Integer size) {
        PageQuery query = PageQuery.of(page, size, List.of(), Set.of("_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addReference(map, "patient", patient);
        FhirStore.SearchPage<CoverageEligibilityResponse> result = store.search(CoverageEligibilityResponse.class, map, query);
        List<EligibilityResultDto> data = result.data().stream().map(this::toDto).toList();
        return ApiResponse.page(data, result.meta());
    }

    private Coverage resolveCoverage(EligibilityCheckRequest request) {
        if (request.coverageId() != null && !request.coverageId().isBlank()) {
            return store.read(Coverage.class, request.coverageId());
        }
        List<Coverage> active = coverageService.activeForPatient(request.patientId());
        return active.isEmpty() ? null : active.getFirst();
    }

    private EligibilityResultDto toDto(CoverageEligibilityResponse response) {
        boolean inforce = !response.getInsurance().isEmpty() && response.getInsuranceFirstRep().getInforce();
        String coverageId = response.getInsurance().isEmpty() ? null : FhirMappingSupport.idOf(response.getInsuranceFirstRep().getCoverage());
        return new EligibilityResultDto(
                FhirMappingSupport.idOf(response.getRequest()),
                response.getIdElement().getIdPart(),
                FhirMappingSupport.idOf(response.getPatient()),
                coverageId,
                response.getOutcome() == null ? null : response.getOutcome().toCode(),
                inforce,
                response.getInsurer() == null ? null : response.getInsurer().getDisplay(),
                null,
                null,
                List.of(),
                response.getDisposition());
    }
}

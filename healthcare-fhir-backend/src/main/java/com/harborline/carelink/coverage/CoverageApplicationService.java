package com.harborline.carelink.coverage;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.Coverage;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class CoverageApplicationService {

    private final FhirStore store;
    private final CoverageMapper mapper;
    private final AuditService auditService;

    public CoverageApplicationService(FhirStore store, CoverageMapper mapper, AuditService auditService) {
        this.store = store;
        this.mapper = mapper;
        this.auditService = auditService;
    }

    public CoverageDto create(CoverageDto dto) {
        store.requireReference("Patient", dto.patientId(), "Coverage.beneficiary");
        if (dto.organizationId() != null && !dto.organizationId().isBlank()) {
            store.requireReference("Organization", dto.organizationId(), "Coverage.payor");
        }
        Coverage created = store.create(mapper.toFhir(dto));
        auditService.record("WRITE", "Coverage", created.getIdElement().getIdPart(), "SUCCESS");
        return mapper.toDto(created);
    }

    public CoverageDto get(String id) {
        Coverage coverage = store.read(Coverage.class, id);
        auditService.record("READ", "Coverage", id, "SUCCESS");
        return mapper.toDto(coverage);
    }

    public ApiResponse<List<CoverageDto>> search(String patient, Integer page, Integer size, List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addReference(map, "beneficiary", patient);
        FhirStore.SearchPage<Coverage> result = store.search(Coverage.class, map, query);
        auditService.record("READ", "Coverage", null, "SUCCESS");
        return ApiResponse.page(result.data().stream().map(mapper::toDto).toList(), result.meta());
    }

    public List<Coverage> activeForPatient(String patientId) {
        SearchParameterMap map = store.map();
        store.addReference(map, "beneficiary", patientId);
        store.addToken(map, "status", null, "active");
        return store.search(Coverage.class, map, PageQuery.of(0, 20, List.of(), Set.of("_lastUpdated"))).data();
    }
}

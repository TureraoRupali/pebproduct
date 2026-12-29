package com.harborline.carelink.allergyintolerance;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.AllergyIntolerance;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class AllergyIntoleranceApplicationService {

    private final FhirStore store;
    private final AllergyIntoleranceMapper mapper;
    private final AuditService auditService;

    public AllergyIntoleranceApplicationService(FhirStore store, AllergyIntoleranceMapper mapper, AuditService auditService) {
        this.store = store;
        this.mapper = mapper;
        this.auditService = auditService;
    }

    public AllergyIntoleranceDto create(AllergyIntoleranceDto dto) {
        store.requireReference("Patient", dto.patientId(), "AllergyIntolerance.patient");
        AllergyIntolerance created = store.create(mapper.toFhir(dto));
        auditService.record("WRITE", "AllergyIntolerance", created.getIdElement().getIdPart(), "SUCCESS");
        return mapper.toDto(created);
    }

    public AllergyIntoleranceDto get(String id) {
        AllergyIntolerance allergy = store.read(AllergyIntolerance.class, id);
        auditService.record("READ", "AllergyIntolerance", id, "SUCCESS");
        return mapper.toDto(allergy);
    }

    public ApiResponse<List<AllergyIntoleranceDto>> search(String patient, String clinicalStatus, Integer page, Integer size, List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addReference(map, "patient", patient);
        store.addToken(map, "clinical-status", null, clinicalStatus);
        FhirStore.SearchPage<AllergyIntolerance> result = store.search(AllergyIntolerance.class, map, query);
        return ApiResponse.page(result.data().stream().map(mapper::toDto).toList(), result.meta());
    }

    public AllergyIntoleranceDto update(String id, AllergyIntoleranceDto dto) {
        AllergyIntolerance updated = mapper.toFhir(dto);
        updated.setId(id);
        AllergyIntolerance saved = store.update(updated, dto.versionId());
        auditService.record("WRITE", "AllergyIntolerance", id, "SUCCESS");
        return mapper.toDto(saved);
    }
}

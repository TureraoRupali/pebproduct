package com.harborline.carelink.condition;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.Condition;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class ConditionApplicationService {

    private final FhirStore store;
    private final ConditionMapper mapper;
    private final AuditService auditService;

    public ConditionApplicationService(FhirStore store, ConditionMapper mapper, AuditService auditService) {
        this.store = store;
        this.mapper = mapper;
        this.auditService = auditService;
    }

    public ConditionDto create(ConditionDto dto) {
        store.requireReference("Patient", dto.patientId(), "Condition.subject");
        Condition created = store.create(mapper.toFhir(dto));
        auditService.record("WRITE", "Condition", created.getIdElement().getIdPart(), "SUCCESS");
        return mapper.toDto(created);
    }

    public ConditionDto get(String id) {
        Condition condition = store.read(Condition.class, id);
        auditService.record("READ", "Condition", id, "SUCCESS");
        return mapper.toDto(condition);
    }

    public ApiResponse<List<ConditionDto>> search(String patient, String clinicalStatus, String code, String onsetDate,
                                                  Integer page, Integer size, List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("onset-date", "_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addReference(map, "patient", patient);
        store.addToken(map, "clinical-status", null, clinicalStatus);
        store.addToken(map, "code", null, code);
        store.addDate(map, "onset-date", onsetDate);
        FhirStore.SearchPage<Condition> result = store.search(Condition.class, map, query);
        return ApiResponse.page(result.data().stream().map(mapper::toDto).toList(), result.meta());
    }

    public ConditionDto update(String id, ConditionDto dto) {
        Condition updated = mapper.toFhir(dto);
        updated.setId(id);
        Condition saved = store.update(updated, dto.versionId());
        auditService.record("WRITE", "Condition", id, "SUCCESS");
        return mapper.toDto(saved);
    }
}

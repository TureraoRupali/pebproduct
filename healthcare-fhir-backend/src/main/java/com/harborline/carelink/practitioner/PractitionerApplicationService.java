package com.harborline.carelink.practitioner;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.Practitioner;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class PractitionerApplicationService {

    private final FhirStore store;
    private final PractitionerMapper mapper;
    private final AuditService auditService;

    public PractitionerApplicationService(FhirStore store, PractitionerMapper mapper, AuditService auditService) {
        this.store = store;
        this.mapper = mapper;
        this.auditService = auditService;
    }

    public PractitionerDto create(PractitionerDto dto) {
        Practitioner created = store.create(mapper.toFhir(dto));
        auditService.record("WRITE", "Practitioner", created.getIdElement().getIdPart(), "SUCCESS");
        return mapper.toDto(created);
    }

    public PractitionerDto get(String id) {
        Practitioner practitioner = store.read(Practitioner.class, id);
        auditService.record("READ", "Practitioner", id, "SUCCESS");
        return mapper.toDto(practitioner);
    }

    public ApiResponse<List<PractitionerDto>> search(String name, String identifier, Integer page, Integer size, List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("family", "_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addString(map, "name", name);
        store.addToken(map, "identifier", null, identifier);
        FhirStore.SearchPage<Practitioner> result = store.search(Practitioner.class, map, query);
        return ApiResponse.page(result.data().stream().map(mapper::toDto).toList(), result.meta());
    }

    public PractitionerDto update(String id, PractitionerDto dto) {
        Practitioner updated = mapper.toFhir(dto);
        updated.setId(id);
        Practitioner saved = store.update(updated, dto.versionId());
        auditService.record("WRITE", "Practitioner", id, "SUCCESS");
        return mapper.toDto(saved);
    }
}

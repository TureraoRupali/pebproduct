package com.harborline.carelink.encounter;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.Encounter;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class EncounterApplicationService {

    private final FhirStore store;
    private final EncounterMapper mapper;
    private final AuditService auditService;

    public EncounterApplicationService(FhirStore store, EncounterMapper mapper, AuditService auditService) {
        this.store = store;
        this.mapper = mapper;
        this.auditService = auditService;
    }

    public EncounterDto create(EncounterDto dto) {
        store.requireReference("Patient", dto.patientId(), "Encounter.subject");
        if (dto.practitionerId() != null) {
            store.requireReference("Practitioner", dto.practitionerId(), "Encounter.participant");
        }
        if (dto.organizationId() != null) {
            store.requireReference("Organization", dto.organizationId(), "Encounter.serviceProvider");
        }
        Encounter created = store.create(mapper.toFhir(dto));
        auditService.record("WRITE", "Encounter", created.getIdElement().getIdPart(), "SUCCESS");
        return mapper.toDto(created);
    }

    public EncounterDto get(String id) {
        Encounter encounter = store.read(Encounter.class, id);
        auditService.record("READ", "Encounter", id, "SUCCESS");
        return mapper.toDto(encounter);
    }

    public ApiResponse<List<EncounterDto>> search(String patient, String status, String date, String type, String practitioner,
                                                  Integer page, Integer size, List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("date", "status", "_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addReference(map, "patient", patient);
        store.addToken(map, "status", null, status);
        store.addDate(map, "date", date);
        store.addToken(map, "type", null, type);
        store.addReference(map, "practitioner", practitioner);
        FhirStore.SearchPage<Encounter> result = store.search(Encounter.class, map, query);
        return ApiResponse.page(result.data().stream().map(mapper::toDto).toList(), result.meta());
    }
}

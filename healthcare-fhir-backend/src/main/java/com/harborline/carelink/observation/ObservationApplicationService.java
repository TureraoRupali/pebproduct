package com.harborline.carelink.observation;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.Observation;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class ObservationApplicationService {

    private final FhirStore store;
    private final ObservationMapper mapper;
    private final AuditService auditService;

    public ObservationApplicationService(FhirStore store, ObservationMapper mapper, AuditService auditService) {
        this.store = store;
        this.mapper = mapper;
        this.auditService = auditService;
    }

    public ObservationDto create(ObservationDto dto) {
        store.requireReference("Patient", dto.patientId(), "Observation.subject");
        if (dto.encounterId() != null) {
            store.requireReference("Encounter", dto.encounterId(), "Observation.encounter");
        }
        Observation created = store.create(mapper.toFhir(dto));
        auditService.record("WRITE", "Observation", created.getIdElement().getIdPart(), "SUCCESS");
        return mapper.toDto(created);
    }

    public ObservationDto get(String id) {
        Observation observation = store.read(Observation.class, id);
        auditService.record("READ", "Observation", id, "SUCCESS");
        return mapper.toDto(observation);
    }

    public ApiResponse<List<ObservationDto>> search(String patient, String encounter, String status, String category,
                                                    String code, String date, Integer page, Integer size, List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("date", "status", "_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addReference(map, "patient", patient);
        store.addReference(map, "encounter", encounter);
        store.addToken(map, "status", null, status);
        store.addToken(map, "category", null, category);
        store.addToken(map, "code", null, code);
        store.addDate(map, "date", date);
        FhirStore.SearchPage<Observation> result = store.search(Observation.class, map, query);
        return ApiResponse.page(result.data().stream().map(mapper::toDto).toList(), result.meta());
    }
}

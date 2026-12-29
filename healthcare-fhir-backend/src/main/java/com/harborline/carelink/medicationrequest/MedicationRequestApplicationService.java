package com.harborline.carelink.medicationrequest;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.MedicationRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class MedicationRequestApplicationService {

    private final FhirStore store;
    private final MedicationRequestMapper mapper;
    private final AuditService auditService;

    public MedicationRequestApplicationService(FhirStore store, MedicationRequestMapper mapper, AuditService auditService) {
        this.store = store;
        this.mapper = mapper;
        this.auditService = auditService;
    }

    public MedicationRequestDto create(MedicationRequestDto dto) {
        store.requireReference("Patient", dto.patientId(), "MedicationRequest.subject");
        store.requireReference("Practitioner", dto.requesterId(), "MedicationRequest.requester");
        MedicationRequest created = store.create(mapper.toFhir(dto));
        auditService.record("WRITE", "MedicationRequest", created.getIdElement().getIdPart(), "SUCCESS");
        return mapper.toDto(created);
    }

    public MedicationRequestDto get(String id) {
        MedicationRequest request = store.read(MedicationRequest.class, id);
        auditService.record("READ", "MedicationRequest", id, "SUCCESS");
        return mapper.toDto(request);
    }

    public ApiResponse<List<MedicationRequestDto>> search(String patient, String status, String intent, String authoredon,
                                                          Integer page, Integer size, List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("authoredon", "status", "_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addReference(map, "patient", patient);
        store.addToken(map, "status", null, status);
        store.addToken(map, "intent", null, intent);
        store.addDate(map, "authoredon", authoredon);
        FhirStore.SearchPage<MedicationRequest> result = store.search(MedicationRequest.class, map, query);
        return ApiResponse.page(result.data().stream().map(mapper::toDto).toList(), result.meta());
    }

    public MedicationRequestDto update(String id, MedicationRequestDto dto) {
        MedicationRequest updated = mapper.toFhir(dto);
        updated.setId(id);
        MedicationRequest saved = store.update(updated, dto.versionId());
        auditService.record("WRITE", "MedicationRequest", id, "SUCCESS");
        return mapper.toDto(saved);
    }
}

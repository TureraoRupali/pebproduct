package com.harborline.carelink.procedure;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.Procedure;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class ProcedureApplicationService {

    private final FhirStore store;
    private final ProcedureMapper mapper;
    private final AuditService auditService;

    public ProcedureApplicationService(FhirStore store, ProcedureMapper mapper, AuditService auditService) {
        this.store = store;
        this.mapper = mapper;
        this.auditService = auditService;
    }

    public ProcedureDto create(ProcedureDto dto) {
        store.requireReference("Patient", dto.patientId(), "Procedure.subject");
        Procedure created = store.create(mapper.toFhir(dto));
        auditService.record("WRITE", "Procedure", created.getIdElement().getIdPart(), "SUCCESS");
        return mapper.toDto(created);
    }

    public ProcedureDto get(String id) {
        Procedure procedure = store.read(Procedure.class, id);
        auditService.record("READ", "Procedure", id, "SUCCESS");
        return mapper.toDto(procedure);
    }

    public ApiResponse<List<ProcedureDto>> search(String patient, String status, String date, String code,
                                                  Integer page, Integer size, List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("date", "status", "_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addReference(map, "patient", patient);
        store.addToken(map, "status", null, status);
        store.addDate(map, "date", date);
        store.addToken(map, "code", null, code);
        FhirStore.SearchPage<Procedure> result = store.search(Procedure.class, map, query);
        return ApiResponse.page(result.data().stream().map(mapper::toDto).toList(), result.meta());
    }
}

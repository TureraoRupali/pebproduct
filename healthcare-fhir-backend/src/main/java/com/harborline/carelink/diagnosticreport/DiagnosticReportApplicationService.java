package com.harborline.carelink.diagnosticreport;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.DiagnosticReport;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class DiagnosticReportApplicationService {

    private final FhirStore store;
    private final DiagnosticReportMapper mapper;
    private final AuditService auditService;

    public DiagnosticReportApplicationService(FhirStore store, DiagnosticReportMapper mapper, AuditService auditService) {
        this.store = store;
        this.mapper = mapper;
        this.auditService = auditService;
    }

    public DiagnosticReportDto create(DiagnosticReportDto dto) {
        store.requireReference("Patient", dto.patientId(), "DiagnosticReport.subject");
        if (dto.resultObservationIds() != null) {
            dto.resultObservationIds().forEach(id -> store.requireReference("Observation", id, "DiagnosticReport.result"));
        }
        DiagnosticReport created = store.create(mapper.toFhir(dto));
        auditService.record("WRITE", "DiagnosticReport", created.getIdElement().getIdPart(), "SUCCESS");
        return mapper.toDto(created);
    }

    public DiagnosticReportDto get(String id) {
        DiagnosticReport report = store.read(DiagnosticReport.class, id);
        auditService.record("READ", "DiagnosticReport", id, "SUCCESS");
        return mapper.toDto(report);
    }

    public ApiResponse<List<DiagnosticReportDto>> search(String patient, String status, String category, String date, String code,
                                                         Integer page, Integer size, List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("date", "status", "_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addReference(map, "patient", patient);
        store.addToken(map, "status", null, status);
        store.addToken(map, "category", null, category);
        store.addDate(map, "date", date);
        store.addToken(map, "code", null, code);
        FhirStore.SearchPage<DiagnosticReport> result = store.search(DiagnosticReport.class, map, query);
        return ApiResponse.page(result.data().stream().map(mapper::toDto).toList(), result.meta());
    }
}

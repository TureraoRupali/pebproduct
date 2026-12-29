package com.harborline.carelink.patient;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiException;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.config.HarborlineProperties;
import com.harborline.carelink.fhir.FhirStore;
import com.harborline.carelink.security.CurrentUser;
import org.hl7.fhir.r4.model.Patient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class PatientApplicationService {

    private final FhirStore store;
    private final PatientMapper mapper;
    private final AuditService auditService;
    private final HarborlineProperties properties;
    private final CurrentUser currentUser;

    public PatientApplicationService(
            FhirStore store,
            PatientMapper mapper,
            AuditService auditService,
            HarborlineProperties properties,
            CurrentUser currentUser) {
        this.store = store;
        this.mapper = mapper;
        this.auditService = auditService;
        this.properties = properties;
        this.currentUser = currentUser;
    }

    public PatientDto create(PatientDto dto) {
        if (findByMrn(dto.mrn()) != null) {
            throw ApiException.conflict("Duplicate MRN");
        }
        Patient created = store.create(mapper.toFhir(dto));
        auditService.record("WRITE", "Patient", created.getIdElement().getIdPart(), "SUCCESS");
        return mapper.toDto(created);
    }

    public PatientDto get(String id) {
        if (currentUser.hasRole("PATIENT") && currentUser.patientClaim() != null && !id.equals(currentUser.patientClaim())) {
            throw ApiException.forbidden("Patient compartment does not include this resource");
        }
        Patient patient = store.read(Patient.class, id);
        auditService.record("READ", "Patient", id, "SUCCESS");
        return mapper.toDto(patient);
    }

    public ApiResponse<List<PatientDto>> search(
            String family, String given, String birthdate, String gender, String identifier,
            String phone, String email, Integer page, Integer size, List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("family", "birthdate", "_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addString(map, "family", family);
        store.addString(map, "given", given);
        store.addDate(map, "birthdate", birthdate);
        store.addToken(map, "gender", null, gender);
        store.addToken(map, "identifier", properties.getMrnSystem(), identifier);
        store.addToken(map, "phone", null, phone);
        store.addToken(map, "email", null, email);
        FhirStore.SearchPage<Patient> result = store.search(Patient.class, map, query);
        auditService.record("READ", "Patient", null, "SUCCESS");
        return ApiResponse.page(result.data().stream().map(mapper::toDto).toList(), result.meta());
    }

    public PatientDto update(String id, PatientDto dto) {
        Patient existing = store.read(Patient.class, id);
        Patient updated = mapper.toFhir(dto);
        updated.setId(existing.getIdElement().getIdPart());
        Patient saved = store.update(updated, dto.versionId());
        auditService.record("WRITE", "Patient", id, "SUCCESS");
        return mapper.toDto(saved);
    }

    public void delete(String id) {
        store.delete(Patient.class, id);
        auditService.record("DELETE", "Patient", id, "SUCCESS");
    }

    private Patient findByMrn(String mrn) {
        SearchParameterMap map = store.map();
        store.addToken(map, "identifier", properties.getMrnSystem(), mrn);
        FhirStore.SearchPage<Patient> page = store.search(Patient.class, map, PageQuery.of(0, 1, List.of(), Set.of("family")));
        return page.data().isEmpty() ? null : page.data().getFirst();
    }
}

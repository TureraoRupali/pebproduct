package com.harborline.carelink.appointment;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiException;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.CodingDto;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.encounter.EncounterApplicationService;
import com.harborline.carelink.encounter.EncounterDto;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.Appointment;
import org.springframework.stereotype.Service;

import java.time.Instant;

import java.util.List;
import java.util.Set;

@Service
public class AppointmentApplicationService {

    private final FhirStore store;
    private final AppointmentMapper mapper;
    private final AuditService auditService;
    private final EncounterApplicationService encounterService;

    public AppointmentApplicationService(
            FhirStore store,
            AppointmentMapper mapper,
            AuditService auditService,
            EncounterApplicationService encounterService) {
        this.store = store;
        this.mapper = mapper;
        this.auditService = auditService;
        this.encounterService = encounterService;
    }

    public AppointmentDto create(AppointmentDto dto) {
        store.requireReference("Patient", dto.patientId(), "Appointment.participant");
        store.requireReference("Practitioner", dto.practitionerId(), "Appointment.participant");
        if (dto.start() == null || dto.end() == null) {
            throw ApiException.validation("Appointment.start and Appointment.end are required", List.of());
        }
        Appointment created = store.create(mapper.toFhir(dto));
        auditService.record("WRITE", "Appointment", created.getIdElement().getIdPart(), "SUCCESS");
        return mapper.toDto(created);
    }

    public AppointmentDto get(String id) {
        Appointment appointment = store.read(Appointment.class, id);
        auditService.record("READ", "Appointment", id, "SUCCESS");
        return mapper.toDto(appointment);
    }

    public ApiResponse<List<AppointmentDto>> search(String patient, String practitioner, String status, String date,
                                                    Integer page, Integer size, List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("date", "status", "_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addReference(map, "patient", patient);
        store.addReference(map, "practitioner", practitioner);
        store.addToken(map, "status", null, status);
        store.addDate(map, "date", date);
        FhirStore.SearchPage<Appointment> result = store.search(Appointment.class, map, query);
        return ApiResponse.page(result.data().stream().map(mapper::toDto).toList(), result.meta());
    }

    public AppointmentDto update(String id, AppointmentDto dto) {
        Appointment updated = mapper.toFhir(dto);
        updated.setId(id);
        Appointment saved = store.update(updated, dto.versionId());
        auditService.record("WRITE", "Appointment", id, "SUCCESS");
        return mapper.toDto(saved);
    }

    public EncounterDto checkIn(String id) {
        Appointment appointment = store.read(Appointment.class, id);
        AppointmentDto current = mapper.toDto(appointment);
        AppointmentDto arrived = new AppointmentDto(
                current.id(),
                current.versionId(),
                "arrived",
                current.start(),
                current.end(),
                current.patientId(),
                current.practitionerId(),
                current.description());
        update(id, arrived);
        EncounterDto encounter = encounterService.create(new EncounterDto(
                null,
                null,
                current.patientId(),
                "in-progress",
                "AMB",
                new CodingDto("http://snomed.info/sct", "185389009", "Follow-up visit"),
                Instant.now().toString(),
                null,
                current.practitionerId(),
                null,
                current.description() == null ? "Appointment check-in" : current.description()));
        auditService.record("WRITE", "Encounter", encounter.id(), "SUCCESS");
        return encounter;
    }
}

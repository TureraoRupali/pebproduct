package com.harborline.carelink.practitionerrole;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.Organization;
import org.hl7.fhir.r4.model.Practitioner;
import org.hl7.fhir.r4.model.PractitionerRole;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class PractitionerRoleApplicationService {

    private final FhirStore store;
    private final PractitionerRoleMapper mapper;
    private final AuditService auditService;

    public PractitionerRoleApplicationService(
            FhirStore store, PractitionerRoleMapper mapper, AuditService auditService) {
        this.store = store;
        this.mapper = mapper;
        this.auditService = auditService;
    }

    public PractitionerRoleDto create(PractitionerRoleDto dto) {
        store.requireReference("Practitioner", dto.practitionerId(), "practitionerId");
        store.requireReference("Organization", dto.organizationId(), "organizationId");
        PractitionerRole role = mapper.toFhir(dto);
        copyContact(role, dto);
        PractitionerRole created = store.create(role);
        auditService.record("WRITE", "PractitionerRole", created.getIdElement().getIdPart(), "SUCCESS");
        return mapper.toDto(created);
    }

    public PractitionerRoleDto get(String id) {
        PractitionerRole role = store.read(PractitionerRole.class, id);
        auditService.record("READ", "PractitionerRole", id, "SUCCESS");
        return mapper.toDto(role);
    }

    public ApiResponse<List<PractitionerRoleDto>> search(
            String practitioner, String organization, Integer page, Integer size, List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addReference(map, "practitioner", practitioner);
        store.addReference(map, "organization", organization);
        FhirStore.SearchPage<PractitionerRole> result = store.search(PractitionerRole.class, map, query);
        auditService.record("READ", "PractitionerRole", null, "SUCCESS");
        return ApiResponse.page(result.data().stream().map(mapper::toDto).toList(), result.meta());
    }

    public PractitionerRoleDto update(String id, PractitionerRoleDto dto) {
        store.requireReference("Practitioner", dto.practitionerId(), "practitionerId");
        store.requireReference("Organization", dto.organizationId(), "organizationId");
        PractitionerRole updated = mapper.toFhir(dto);
        copyContact(updated, dto);
        updated.setId(id);
        PractitionerRole saved = store.update(updated, dto.versionId());
        auditService.record("WRITE", "PractitionerRole", id, "SUCCESS");
        return mapper.toDto(saved);
    }

    private void copyContact(PractitionerRole role, PractitionerRoleDto dto) {
        Practitioner practitioner = store.read(Practitioner.class, dto.practitionerId());
        if (!practitioner.getTelecom().isEmpty()) {
            role.setTelecom(practitioner.getTelecom());
            return;
        }
        Organization organization = store.read(Organization.class, dto.organizationId());
        if (!organization.getTelecom().isEmpty()) {
            role.setTelecom(organization.getTelecom());
        }
    }
}

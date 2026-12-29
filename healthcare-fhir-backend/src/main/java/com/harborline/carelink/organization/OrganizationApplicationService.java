package com.harborline.carelink.organization;

import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.fhir.FhirStore;
import org.hl7.fhir.r4.model.Organization;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class OrganizationApplicationService {

    private final FhirStore store;
    private final OrganizationMapper mapper;
    private final AuditService auditService;

    public OrganizationApplicationService(FhirStore store, OrganizationMapper mapper, AuditService auditService) {
        this.store = store;
        this.mapper = mapper;
        this.auditService = auditService;
    }

    public OrganizationDto create(OrganizationDto dto) {
        Organization created = store.create(mapper.toFhir(dto));
        auditService.record("WRITE", "Organization", created.getIdElement().getIdPart(), "SUCCESS");
        return mapper.toDto(created);
    }

    public OrganizationDto get(String id) {
        Organization organization = store.read(Organization.class, id);
        auditService.record("READ", "Organization", id, "SUCCESS");
        return mapper.toDto(organization);
    }

    public ApiResponse<List<OrganizationDto>> search(String name, String identifier, Integer page, Integer size, List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("name", "_lastUpdated"));
        SearchParameterMap map = store.map();
        store.addString(map, "name", name);
        store.addToken(map, "identifier", null, identifier);
        FhirStore.SearchPage<Organization> result = store.search(Organization.class, map, query);
        return ApiResponse.page(result.data().stream().map(mapper::toDto).toList(), result.meta());
    }

    public OrganizationDto update(String id, OrganizationDto dto) {
        Organization updated = mapper.toFhir(dto);
        updated.setId(id);
        Organization saved = store.update(updated, dto.versionId());
        auditService.record("WRITE", "Organization", id, "SUCCESS");
        return mapper.toDto(saved);
    }
}

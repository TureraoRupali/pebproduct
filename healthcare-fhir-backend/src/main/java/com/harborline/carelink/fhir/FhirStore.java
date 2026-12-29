package com.harborline.carelink.fhir;

import ca.uhn.fhir.jpa.api.dao.DaoRegistry;
import ca.uhn.fhir.jpa.api.dao.IFhirResourceDao;
import ca.uhn.fhir.jpa.api.dao.IFhirSystemDao;
import ca.uhn.fhir.jpa.searchparam.SearchParameterMap;
import ca.uhn.fhir.rest.api.SortOrderEnum;
import ca.uhn.fhir.rest.api.SortSpec;
import ca.uhn.fhir.rest.api.server.IBundleProvider;
import ca.uhn.fhir.rest.api.server.SystemRequestDetails;
import ca.uhn.fhir.rest.param.DateParam;
import ca.uhn.fhir.rest.param.ReferenceParam;
import ca.uhn.fhir.rest.param.StringParam;
import ca.uhn.fhir.rest.param.TokenParam;
import com.harborline.carelink.common.ApiException;
import com.harborline.carelink.common.PageMeta;
import com.harborline.carelink.common.PageQuery;
import com.harborline.carelink.realtime.FhirChangeEvent;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.instance.model.api.IIdType;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.Resource;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class FhirStore {

    private final DaoRegistry daoRegistry;
    private final IFhirSystemDao<org.hl7.fhir.r4.model.Bundle, org.hl7.fhir.r4.model.Meta> systemDao;
    private final UsCoreValidator validator;
    private final ApplicationEventPublisher events;

    public FhirStore(
            @Lazy DaoRegistry daoRegistry,
            @Lazy IFhirSystemDao<org.hl7.fhir.r4.model.Bundle, org.hl7.fhir.r4.model.Meta> systemDao,
            UsCoreValidator validator,
            ApplicationEventPublisher events) {
        this.daoRegistry = daoRegistry;
        this.systemDao = systemDao;
        this.validator = validator;
        this.events = events;
    }

    @SuppressWarnings("unchecked")
    public <T extends IBaseResource> IFhirResourceDao<T> dao(Class<T> type) {
        return (IFhirResourceDao<T>) daoRegistry.getResourceDao(type);
    }

    @SuppressWarnings("unchecked")
    public <T extends Resource> T create(T resource) {
        validator.validateOrThrow(resource);
        IFhirResourceDao<T> resourceDao = (IFhirResourceDao<T>) daoRegistry.getResourceDao(resource.getClass());
        IIdType id = resourceDao.create(resource, request()).getId();
        T created = read((Class<T>) resource.getClass(), id.getIdPart());
        publish("CREATE", created);
        return created;
    }

    @SuppressWarnings("unchecked")
    public <T extends Resource> T update(T resource, String expectedVersion) {
        Class<T> type = (Class<T>) resource.getClass();
        T current = read(type, resource.getIdElement().getIdPart());
        if (expectedVersion != null && current.getMeta() != null && current.getMeta().getVersionId() != null
                && !expectedVersion.equals(current.getMeta().getVersionId())) {
            throw ApiException.conflict("Version conflict");
        }
        validator.validateOrThrow(resource);
        IFhirResourceDao<T> resourceDao = (IFhirResourceDao<T>) daoRegistry.getResourceDao(type);
        resourceDao.update(resource, request());
        T saved = read(type, resource.getIdElement().getIdPart());
        publish("UPDATE", saved);
        return saved;
    }

    @SuppressWarnings("unchecked")
    public <T extends Resource> T read(Class<T> type, String id) {
        try {
            return (T) daoRegistry.getResourceDao(type).read(new IdType(type.getSimpleName(), id), request());
        } catch (ca.uhn.fhir.rest.server.exceptions.ResourceNotFoundException
                 | ca.uhn.fhir.rest.server.exceptions.ResourceGoneException ex) {
            throw ApiException.notFound(type.getSimpleName() + " was not found");
        }
    }

    public void delete(Class<? extends Resource> type, String id) {
        dao(type).delete(new IdType(type.getSimpleName(), id), request());
        events.publishEvent(new FhirChangeEvent("DELETE", type.getSimpleName(), id, Instant.now()));
    }

    private void publish(String action, Resource resource) {
        events.publishEvent(new FhirChangeEvent(
                action,
                resource.fhirType(),
                resource.getIdElement().getIdPart(),
                Instant.now()));
    }

    public boolean exists(String resourceType, String id) {
        try {
            daoRegistry.getResourceDao(resourceType).read(new IdType(resourceType, id), request());
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public void requireReference(String resourceType, String id, String field) {
        if (id == null || id.isBlank() || !exists(resourceType, id)) {
            throw ApiException.fhirReference(field + " does not exist locally");
        }
    }

    public <T extends Resource> SearchPage<T> search(Class<T> type, SearchParameterMap map, PageQuery page) {
        applyPaging(map, page);
        map.setLoadSynchronous(true);
        IBundleProvider provider = dao(type).search(map, request());
        int from = page.offset();
        int to = from + page.size();
        List<IBaseResource> resources = provider.getResources(from, to);
        Integer reported = provider.size();
        int total = reported == null ? from + resources.size() : reported;
        if (total < from + resources.size()) {
            total = from + resources.size();
        }
        List<T> typed = new ArrayList<>();
        for (IBaseResource resource : resources) {
            typed.add(type.cast(resource));
        }
        int totalPages = page.size() == 0 ? 0 : (int) Math.ceil(total / (double) page.size());
        return new SearchPage<>(typed, new PageMeta(page.page(), page.size(), total, totalPages, page.sort()));
    }

    public Bundle transaction(Bundle bundle) {
        if (bundle.getType() != Bundle.BundleType.TRANSACTION && bundle.getType() != Bundle.BundleType.BATCH) {
            throw ApiException.badRequest("Bundle type must be transaction or batch");
        }
        for (Bundle.BundleEntryComponent entry : bundle.getEntry()) {
            if (entry.getResource() != null) {
                validator.validateOrThrow(entry.getResource());
            }
        }
        Bundle result = systemDao.transaction(request(), bundle);
        events.publishEvent(new FhirChangeEvent("WRITE", "Bundle", result.getIdElement().getIdPart(), Instant.now()));
        return result;
    }

    public SearchParameterMap map() {
        return new SearchParameterMap();
    }

    public void addString(SearchParameterMap map, String name, String value) {
        if (value != null && !value.isBlank()) {
            map.add(name, new StringParam(value));
        }
    }

    public void addToken(SearchParameterMap map, String name, String system, String value) {
        if (value != null && !value.isBlank()) {
            map.add(name, system == null ? new TokenParam(value) : new TokenParam(system, value));
        }
    }

    public void addReference(SearchParameterMap map, String name, String id) {
        if (id != null && !id.isBlank()) {
            map.add(name, new ReferenceParam(id));
        }
    }

    public void addDate(SearchParameterMap map, String name, String value) {
        if (value != null && !value.isBlank()) {
            map.add(name, new DateParam(value));
        }
    }

    private void applyPaging(SearchParameterMap map, PageQuery page) {
        SortSpec sort = null;
        for (String fhirSort : page.fhirSort("_lastUpdated")) {
            boolean desc = fhirSort.startsWith("-");
            String field = desc ? fhirSort.substring(1) : fhirSort;
            if ("_lastUpdated".equals(field)) {
                field = "_lastUpdated";
            }
            SortSpec next = new SortSpec(field, desc ? SortOrderEnum.DESC : SortOrderEnum.ASC);
            if (sort == null) {
                sort = next;
            } else {
                sort.setChain(next);
            }
        }
        map.setSort(sort);
    }

    public SystemRequestDetails request() {
        return new SystemRequestDetails();
    }

    public record SearchPage<T>(List<T> data, PageMeta meta) {
    }
}

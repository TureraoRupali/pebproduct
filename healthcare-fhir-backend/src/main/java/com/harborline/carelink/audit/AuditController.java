package com.harborline.carelink.audit;

import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageMeta;
import com.harborline.carelink.common.PageQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/audit-events")
public class AuditController {

    private final AuditEventRepository repository;

    public AuditController(AuditEventRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('AUDITOR','ADMIN')")
    public ApiResponse<List<AuditEventDto>> search(
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) String resourceId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) List<String> sort) {
        PageQuery query = PageQuery.of(page, size, sort, Set.of("occurredAt"));
        Page<AuditEvent> result = repository.search(
                actor, resourceType, resourceId, from, to,
                PageRequest.of(query.page(), query.size(), Sort.by(Sort.Direction.DESC, "occurredAt")));
        List<AuditEventDto> data = result.getContent().stream().map(AuditEventDto::from).toList();
        return ApiResponse.page(data, new PageMeta(query.page(), query.size(), result.getTotalElements(), result.getTotalPages(), query.sort()));
    }
}

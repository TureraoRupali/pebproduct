package com.harborline.carelink.practitionerrole;

import com.harborline.carelink.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/practitioner-roles")
public class PractitionerRoleController {

    private final PractitionerRoleApplicationService service;

    public PractitionerRoleController(PractitionerRoleApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('REGISTRAR','ADMIN','CLINICIAN')")
    public ApiResponse<PractitionerRoleDto> create(@Valid @RequestBody PractitionerRoleDto dto) {
        return ApiResponse.of(service.create(dto));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<PractitionerRoleDto>> search(
            @RequestParam(required = false) String practitioner,
            @RequestParam(required = false) String organization,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) List<String> sort) {
        return service.search(practitioner, organization, page, size, sort);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<PractitionerRoleDto> get(@PathVariable String id) {
        return ApiResponse.of(service.get(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('REGISTRAR','ADMIN','CLINICIAN')")
    public ApiResponse<PractitionerRoleDto> update(
            @PathVariable String id, @Valid @RequestBody PractitionerRoleDto dto) {
        return ApiResponse.of(service.update(id, dto));
    }
}

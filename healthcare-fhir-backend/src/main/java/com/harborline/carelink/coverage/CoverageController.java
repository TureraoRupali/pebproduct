package com.harborline.carelink.coverage;

import com.harborline.carelink.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/coverages")
public class CoverageController {

    private final CoverageApplicationService service;

    public CoverageController(CoverageApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('REGISTRAR','CARE_COORDINATOR','ADMIN')")
    public ApiResponse<CoverageDto> create(@Valid @RequestBody CoverageDto dto) {
        return ApiResponse.of(service.create(dto));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('REGISTRAR','CARE_COORDINATOR','CLINICIAN','AUDITOR','ADMIN','PATIENT')")
    public ApiResponse<List<CoverageDto>> search(
            @RequestParam(required = false) String patient,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) List<String> sort) {
        return service.search(patient, page, size, sort);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('REGISTRAR','CARE_COORDINATOR','CLINICIAN','AUDITOR','ADMIN','PATIENT')")
    public ApiResponse<CoverageDto> get(@PathVariable String id) {
        return ApiResponse.of(service.get(id));
    }
}

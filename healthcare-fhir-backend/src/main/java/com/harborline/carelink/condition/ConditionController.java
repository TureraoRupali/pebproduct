package com.harborline.carelink.condition;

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
@RequestMapping("/api/conditions")
public class ConditionController {

    private final ConditionApplicationService service;

    public ConditionController(ConditionApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CLINICIAN','CARE_COORDINATOR','ADMIN')")
    public ApiResponse<ConditionDto> create(@Valid @RequestBody ConditionDto dto) {
        return ApiResponse.of(service.create(dto));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<ConditionDto>> search(
            @RequestParam(required = false) String patient,
            @RequestParam(name = "clinical-status", required = false) String clinicalStatus,
            @RequestParam(required = false) String code,
            @RequestParam(name = "onset-date", required = false) String onsetDate,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) List<String> sort) {
        return service.search(patient, clinicalStatus, code, onsetDate, page, size, sort);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<ConditionDto> get(@PathVariable String id) {
        return ApiResponse.of(service.get(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLINICIAN','CARE_COORDINATOR','ADMIN')")
    public ApiResponse<ConditionDto> update(@PathVariable String id, @Valid @RequestBody ConditionDto dto) {
        return ApiResponse.of(service.update(id, dto));
    }
}

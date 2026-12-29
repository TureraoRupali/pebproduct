package com.harborline.carelink.encounter;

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
@RequestMapping("/api/encounters")
public class EncounterController {

    private final EncounterApplicationService service;

    public EncounterController(EncounterApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CLINICIAN','CARE_COORDINATOR','ADMIN')")
    public ApiResponse<EncounterDto> create(@Valid @RequestBody EncounterDto dto) {
        return ApiResponse.of(service.create(dto));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CARE_COORDINATOR','CLINICIAN','ADMIN','AUDITOR','PATIENT')")
    public ApiResponse<List<EncounterDto>> search(
            @RequestParam(required = false) String patient,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String practitioner,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) List<String> sort) {
        return service.search(patient, status, date, type, practitioner, page, size, sort);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CARE_COORDINATOR','CLINICIAN','ADMIN','AUDITOR','PATIENT')")
    public ApiResponse<EncounterDto> get(@PathVariable String id) {
        return ApiResponse.of(service.get(id));
    }
}

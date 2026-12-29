package com.harborline.carelink.appointment;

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
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentApplicationService service;

    public AppointmentController(AppointmentApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('REGISTRAR','CARE_COORDINATOR','CLINICIAN','ADMIN')")
    public ApiResponse<AppointmentDto> create(@Valid @RequestBody AppointmentDto dto) {
        return ApiResponse.of(service.create(dto));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<AppointmentDto>> search(
            @RequestParam(required = false) String patient,
            @RequestParam(required = false) String practitioner,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) List<String> sort) {
        return service.search(patient, practitioner, status, date, page, size, sort);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<AppointmentDto> get(@PathVariable String id) {
        return ApiResponse.of(service.get(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('REGISTRAR','CARE_COORDINATOR','CLINICIAN','ADMIN')")
    public ApiResponse<AppointmentDto> update(@PathVariable String id, @Valid @RequestBody AppointmentDto dto) {
        return ApiResponse.of(service.update(id, dto));
    }

    @PostMapping("/{id}/check-in")
    @PreAuthorize("hasAnyRole('REGISTRAR','CARE_COORDINATOR','CLINICIAN','ADMIN')")
    public ApiResponse<com.harborline.carelink.encounter.EncounterDto> checkIn(@PathVariable String id) {
        return ApiResponse.of(service.checkIn(id));
    }
}

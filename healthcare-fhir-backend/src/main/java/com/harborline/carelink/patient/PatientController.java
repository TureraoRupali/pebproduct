package com.harborline.carelink.patient;

import com.harborline.carelink.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientApplicationService service;

    public PatientController(PatientApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('REGISTRAR','CARE_COORDINATOR','ADMIN')")
    public ApiResponse<PatientDto> create(@Valid @RequestBody PatientDto dto) {
        return ApiResponse.of(service.create(dto));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('REGISTRAR','CARE_COORDINATOR','CLINICIAN','AUDITOR','ADMIN','PATIENT')")
    public ApiResponse<List<PatientDto>> search(
            @RequestParam(required = false) String family,
            @RequestParam(required = false) String given,
            @RequestParam(required = false) String birthdate,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String identifier,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) List<String> sort) {
        return service.search(family, given, birthdate, gender, identifier, phone, email, page, size, sort);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('REGISTRAR','CARE_COORDINATOR','CLINICIAN','AUDITOR','ADMIN','PATIENT')")
    public ApiResponse<PatientDto> get(@PathVariable String id) {
        return ApiResponse.of(service.get(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('REGISTRAR','CARE_COORDINATOR','ADMIN')")
    public ApiResponse<PatientDto> update(@PathVariable String id, @Valid @RequestBody PatientDto dto) {
        return ApiResponse.of(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}

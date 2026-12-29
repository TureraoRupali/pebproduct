package com.harborline.carelink.practitioner;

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
@RequestMapping("/api/practitioners")
public class PractitionerController {

    private final PractitionerApplicationService service;

    public PractitionerController(PractitionerApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('REGISTRAR','ADMIN','CLINICIAN')")
    public ApiResponse<PractitionerDto> create(@Valid @RequestBody PractitionerDto dto) {
        return ApiResponse.of(service.create(dto));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<PractitionerDto>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String identifier,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) List<String> sort) {
        return service.search(name, identifier, page, size, sort);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<PractitionerDto> get(@PathVariable String id) {
        return ApiResponse.of(service.get(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('REGISTRAR','ADMIN','CLINICIAN')")
    public ApiResponse<PractitionerDto> update(@PathVariable String id, @Valid @RequestBody PractitionerDto dto) {
        return ApiResponse.of(service.update(id, dto));
    }
}

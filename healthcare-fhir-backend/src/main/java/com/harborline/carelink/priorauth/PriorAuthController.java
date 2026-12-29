package com.harborline.carelink.priorauth;

import com.harborline.carelink.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prior-authorizations")
public class PriorAuthController {

    private final PriorAuthApplicationService service;

    public PriorAuthController(PriorAuthApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CARE_COORDINATOR','CLINICIAN','ADMIN')")
    public ApiResponse<PriorAuthDto> submit(@Valid @RequestBody PriorAuthRequest request) {
        return ApiResponse.of(service.submit(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CARE_COORDINATOR','CLINICIAN','AUDITOR','ADMIN')")
    public ApiResponse<List<PriorAuthDto>> search(
            @RequestParam(required = false) String patient,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return service.search(patient, page, size);
    }
}

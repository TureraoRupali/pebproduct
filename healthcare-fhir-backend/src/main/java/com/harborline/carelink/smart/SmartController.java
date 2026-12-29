package com.harborline.carelink.smart;

import com.harborline.carelink.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/smart")
public class SmartController {

    private final SmartApplicationService service;

    public SmartController(SmartApplicationService service) {
        this.service = service;
    }

    @GetMapping("/connections")
    @PreAuthorize("hasAnyRole('CARE_COORDINATOR','CLINICIAN','ADMIN')")
    public ApiResponse<List<SmartDtos.ConnectionResponse>> list() {
        return ApiResponse.of(service.listConnections());
    }

    @PostMapping("/connections")
    @PreAuthorize("hasAnyRole('CARE_COORDINATOR','ADMIN')")
    public ApiResponse<SmartDtos.ConnectionResponse> create(@Valid @RequestBody SmartDtos.ConnectionRequest request) {
        return ApiResponse.of(service.createConnection(request));
    }

    @PostMapping("/launches")
    @PreAuthorize("hasAnyRole('CARE_COORDINATOR','CLINICIAN','ADMIN')")
    public ApiResponse<SmartDtos.LaunchResponse> launch(@Valid @RequestBody SmartDtos.LaunchRequest request) {
        return ApiResponse.of(service.startLaunch(request));
    }

    @PostMapping("/launches/callback")
    @PreAuthorize("hasAnyRole('CARE_COORDINATOR','CLINICIAN','ADMIN')")
    public ApiResponse<String> callback(@Valid @RequestBody SmartDtos.CallbackRequest request) {
        service.callback(request);
        return ApiResponse.of("connected");
    }

    @PostMapping("/imports")
    @PreAuthorize("hasAnyRole('CARE_COORDINATOR','CLINICIAN','ADMIN')")
    public ApiResponse<SmartDtos.ImportJobDto> importChart(@Valid @RequestBody SmartDtos.ImportRequest request) {
        return ApiResponse.of(service.importChart(request));
    }

    @GetMapping("/imports/{id}")
    @PreAuthorize("hasAnyRole('CARE_COORDINATOR','CLINICIAN','ADMIN')")
    public ApiResponse<SmartDtos.ImportJobDto> job(@PathVariable UUID id) {
        return ApiResponse.of(service.getJob(id));
    }
}

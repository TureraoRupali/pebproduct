package com.harborline.carelink.dashboard;

import com.harborline.carelink.common.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardApplicationService service;

    public DashboardController(DashboardApplicationService service) {
        this.service = service;
    }

    @GetMapping("/overview")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<DashboardOverviewDto> overview() {
        return ApiResponse.of(service.overview());
    }
}

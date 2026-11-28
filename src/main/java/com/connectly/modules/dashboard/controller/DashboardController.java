package com.connectly.modules.dashboard.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.connectly.common.response.ApiResponse;
import com.connectly.modules.dashboard.dto.response.AdminDashboardResponse;
import com.connectly.modules.dashboard.dto.response.UserDashboardResponse;
import com.connectly.modules.dashboard.service.DashboardService;

@RestController
@RequestMapping("/api")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getAdminDashboard() {
        return ResponseEntity.ok(ApiResponse.success("Admin dashboard retrieved successfully",
                dashboardService.getAdminDashboard()));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<UserDashboardResponse>> getUserDashboard(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Dashboard retrieved successfully",
                dashboardService.getUserDashboard(auth.getName())));
    }
}

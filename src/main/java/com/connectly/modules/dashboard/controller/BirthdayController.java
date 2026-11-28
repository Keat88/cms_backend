package com.connectly.modules.dashboard.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.connectly.common.response.ApiResponse;
import com.connectly.modules.dashboard.dto.response.UpcomingBirthdayResponse;
import com.connectly.modules.dashboard.service.DashboardService;

@RestController
@RequestMapping("/api/birthdays")
public class BirthdayController {

    private final DashboardService dashboardService;

    public BirthdayController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<List<UpcomingBirthdayResponse>>> upcoming(Authentication auth,
            @RequestParam(required = false) Integer days) {
        return ResponseEntity.ok(ApiResponse.success("Upcoming birthdays retrieved successfully",
                dashboardService.getUpcomingBirthdays(auth.getName(), days)));
    }

    @GetMapping("/today")
    public ResponseEntity<ApiResponse<List<UpcomingBirthdayResponse>>> today(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Today's birthdays retrieved successfully",
                dashboardService.getTodayBirthdays(auth.getName())));
    }
}

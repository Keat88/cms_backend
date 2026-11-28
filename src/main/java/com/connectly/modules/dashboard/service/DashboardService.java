package com.connectly.modules.dashboard.service;

import com.connectly.modules.dashboard.dto.response.AdminDashboardResponse;
import com.connectly.modules.dashboard.dto.response.UserDashboardResponse;

import java.util.List;
import com.connectly.modules.dashboard.dto.response.UpcomingBirthdayResponse;

public interface DashboardService {
    AdminDashboardResponse getAdminDashboard();
    UserDashboardResponse getUserDashboard(String email);
    List<UpcomingBirthdayResponse> getUpcomingBirthdays(String email, Integer days);
    List<UpcomingBirthdayResponse> getTodayBirthdays(String email);
}


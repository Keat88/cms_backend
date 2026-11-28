package com.connectly.modules.setting.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.connectly.common.response.ApiResponse;
import com.connectly.modules.setting.dto.request.UpdateSettingsRequest;
import com.connectly.modules.setting.dto.response.UserSettingResponse;
import com.connectly.modules.setting.service.SettingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/settings")
public class SettingController {

    private final SettingService settingService;

    public SettingController(SettingService settingService) {
        this.settingService = settingService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<UserSettingResponse>> getMySettings(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Settings retrieved successfully",
                settingService.getMySettings(auth.getName())));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<UserSettingResponse>> updateMySettings(Authentication auth,
            @Valid @RequestBody UpdateSettingsRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Settings updated successfully",
                settingService.updateMySettings(auth.getName(), request)));
    }
}

package com.connectly.modules.setting.service;

import com.connectly.modules.setting.dto.request.UpdateSettingsRequest;
import com.connectly.modules.setting.dto.response.UserSettingResponse;

public interface SettingService {
    UserSettingResponse getMySettings(String email);
    UserSettingResponse updateMySettings(String email, UpdateSettingsRequest request);
}

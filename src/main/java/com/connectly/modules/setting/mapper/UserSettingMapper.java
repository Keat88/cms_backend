package com.connectly.modules.setting.mapper;

import com.connectly.modules.setting.dto.response.UserSettingResponse;
import com.connectly.modules.setting.entity.UserSetting;

public final class UserSettingMapper {
    private UserSettingMapper() {}
    public static UserSettingResponse toResponse(UserSetting s) {
        UserSettingResponse dto = new UserSettingResponse();
        dto.setTheme(s.getTheme());
        dto.setLanguage(s.getLanguage());
        dto.setEmailNotifications(s.isEmailNotifications());
        dto.setBirthdayReminders(s.isBirthdayReminders());
        dto.setReminderDaysBefore(s.getReminderDaysBefore());
        return dto;
    }
}

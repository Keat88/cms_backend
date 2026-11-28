package com.connectly.modules.setting.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.connectly.common.exception.ResourceNotFoundException;
import com.connectly.modules.setting.dto.request.UpdateSettingsRequest;
import com.connectly.modules.setting.dto.response.UserSettingResponse;
import com.connectly.modules.setting.entity.UserSetting;
import com.connectly.modules.setting.mapper.UserSettingMapper;
import com.connectly.modules.setting.repository.UserSettingRepository;
import com.connectly.modules.setting.service.SettingService;
import com.connectly.modules.user.entity.User;
import com.connectly.modules.user.repository.UserRepository;

@Service
@Transactional
public class SettingServiceImpl implements SettingService {

    private final UserSettingRepository settingRepository;
    private final UserRepository userRepository;

    public SettingServiceImpl(UserSettingRepository settingRepository, UserRepository userRepository) {
        this.settingRepository = settingRepository;
        this.userRepository = userRepository;
    }

    @Override
    public UserSettingResponse getMySettings(String email) {
        User user = currentUser(email);
        UserSetting setting = settingRepository.findByUserId(user.getId()).orElseGet(() -> createDefault(user));
        return UserSettingMapper.toResponse(setting);
    }

    @Override
    public UserSettingResponse updateMySettings(String email, UpdateSettingsRequest request) {
        User user = currentUser(email);
        UserSetting setting = settingRepository.findByUserId(user.getId()).orElseGet(() -> createDefault(user));
        setting.setTheme(request.getTheme().trim());
        setting.setLanguage(request.getLanguage().trim());
        setting.setEmailNotifications(Boolean.TRUE.equals(request.getEmailNotifications()));
        setting.setBirthdayReminders(Boolean.TRUE.equals(request.getBirthdayReminders()));
        setting.setReminderDaysBefore(request.getReminderDaysBefore());
        return UserSettingMapper.toResponse(settingRepository.save(setting));
    }

    private UserSetting createDefault(User user) {
        UserSetting s = new UserSetting();
        s.setUser(user);
        return settingRepository.save(s);
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}

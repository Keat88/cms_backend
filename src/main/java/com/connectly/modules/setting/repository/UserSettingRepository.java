package com.connectly.modules.setting.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.connectly.modules.setting.entity.UserSetting;

public interface UserSettingRepository extends JpaRepository<UserSetting, Long> {
    Optional<UserSetting> findByUserId(Long userId);
}

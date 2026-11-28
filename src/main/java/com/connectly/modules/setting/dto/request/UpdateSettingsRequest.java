package com.connectly.modules.setting.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateSettingsRequest {
    @NotBlank @Size(max = 30)
    private String theme;
    @NotBlank @Size(max = 20)
    private String language;
    @NotNull
    private Boolean emailNotifications;
    @NotNull
    private Boolean birthdayReminders;
    @Min(0) @Max(365)
    private int reminderDaysBefore = 7;

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public Boolean getEmailNotifications() { return emailNotifications; }
    public void setEmailNotifications(Boolean emailNotifications) { this.emailNotifications = emailNotifications; }
    public Boolean getBirthdayReminders() { return birthdayReminders; }
    public void setBirthdayReminders(Boolean birthdayReminders) { this.birthdayReminders = birthdayReminders; }
    public int getReminderDaysBefore() { return reminderDaysBefore; }
    public void setReminderDaysBefore(int reminderDaysBefore) { this.reminderDaysBefore = reminderDaysBefore; }
}

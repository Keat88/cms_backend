package com.connectly.modules.setting.dto.response;

public class UserSettingResponse {
    private String theme;
    private String language;
    private boolean emailNotifications;
    private boolean birthdayReminders;
    private int reminderDaysBefore;

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public boolean isEmailNotifications() { return emailNotifications; }
    public void setEmailNotifications(boolean emailNotifications) { this.emailNotifications = emailNotifications; }
    public boolean isBirthdayReminders() { return birthdayReminders; }
    public void setBirthdayReminders(boolean birthdayReminders) { this.birthdayReminders = birthdayReminders; }
    public int getReminderDaysBefore() { return reminderDaysBefore; }
    public void setReminderDaysBefore(int reminderDaysBefore) { this.reminderDaysBefore = reminderDaysBefore; }
}

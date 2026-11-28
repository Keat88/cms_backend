package com.connectly.modules.dashboard.dto.response;

import java.time.LocalDate;

public class UpcomingBirthdayResponse {
    private Long contactId;
    private String fullName;
    private LocalDate birthday;
    private LocalDate nextBirthday;
    private long daysUntil;

    public UpcomingBirthdayResponse(Long contactId, String fullName, LocalDate birthday, LocalDate nextBirthday, long daysUntil) {
        this.contactId = contactId; this.fullName = fullName; this.birthday = birthday; this.nextBirthday = nextBirthday; this.daysUntil = daysUntil;
    }
    public Long getContactId() { return contactId; }
    public String getFullName() { return fullName; }
    public LocalDate getBirthday() { return birthday; }
    public LocalDate getNextBirthday() { return nextBirthday; }
    public long getDaysUntil() { return daysUntil; }
}

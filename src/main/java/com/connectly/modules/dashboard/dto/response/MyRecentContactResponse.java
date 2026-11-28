package com.connectly.modules.dashboard.dto.response;

import java.time.LocalDateTime;

public class MyRecentContactResponse {
    private Long id;
    private String fullName;
    private String phone;
    private LocalDateTime createdAt;
    public MyRecentContactResponse(Long id, String fullName, String phone, LocalDateTime createdAt) {
        this.id = id; this.fullName = fullName; this.phone = phone; this.createdAt = createdAt;
    }
    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

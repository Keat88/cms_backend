package com.connectly.modules.dashboard.dto.response;

import java.time.LocalDateTime;

public class RecentContactResponse {
    private Long id;
    private String fullName;
    private String ownerName;
    private LocalDateTime createdAt;
    public RecentContactResponse(Long id, String fullName, String ownerName, LocalDateTime createdAt) {
        this.id = id; this.fullName = fullName; this.ownerName = ownerName; this.createdAt = createdAt;
    }
    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getOwnerName() { return ownerName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

package com.connectly.modules.favorite.dto.response;

import java.time.LocalDateTime;

import com.connectly.modules.contact.dto.response.ContactResponse;

public class FavoriteResponse {
    private Long id;
    private LocalDateTime createdAt;
    private ContactResponse contact;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public ContactResponse getContact() { return contact; }
    public void setContact(ContactResponse contact) { this.contact = contact; }
}

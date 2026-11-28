package com.connectly.modules.contact.mapper;

import java.util.Comparator;
import java.util.List;

import com.connectly.modules.contact.dto.response.CategorySummaryResponse;
import com.connectly.modules.contact.dto.response.ContactDetailResponse;
import com.connectly.modules.contact.dto.response.ContactResponse;
import com.connectly.modules.contact.entity.Contact;

public final class ContactMapper {
    private ContactMapper() {}

    public static ContactResponse toResponse(Contact contact) {
        ContactResponse dto = new ContactResponse();
        dto.setId(contact.getId());
        dto.setFullName(contact.getFullName());
        dto.setPhone(contact.getPhone());
        dto.setEmail(contact.getEmail());
        dto.setCompany(contact.getCompany());
        dto.setBirthday(contact.getBirthday());
        dto.setPhoto(contact.getPhoto());
        dto.setOwnerId(contact.getUser().getId());
        dto.setOwnerName(contact.getUser().getFullName());
        dto.setCategories(mapCategories(contact));
        dto.setCreatedAt(contact.getCreatedAt());
        dto.setUpdatedAt(contact.getUpdatedAt());
        return dto;
    }

    public static ContactDetailResponse toDetailResponse(Contact contact) {
        ContactDetailResponse dto = new ContactDetailResponse();
        dto.setId(contact.getId());
        dto.setFullName(contact.getFullName());
        dto.setPhone(contact.getPhone());
        dto.setEmail(contact.getEmail());
        dto.setAddress(contact.getAddress());
        dto.setBirthday(contact.getBirthday());
        dto.setCompany(contact.getCompany());
        dto.setPhoto(contact.getPhoto());
        dto.setDescription(contact.getDescription());
        dto.setOwnerId(contact.getUser().getId());
        dto.setOwnerName(contact.getUser().getFullName());
        dto.setCategories(mapCategories(contact));
        dto.setCreatedAt(contact.getCreatedAt());
        dto.setUpdatedAt(contact.getUpdatedAt());
        return dto;
    }

    private static List<CategorySummaryResponse> mapCategories(Contact contact) {
        return contact.getCategories().stream()
                .map(c -> new CategorySummaryResponse(c.getId(), c.getName()))
                .sorted(Comparator.comparing(CategorySummaryResponse::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}

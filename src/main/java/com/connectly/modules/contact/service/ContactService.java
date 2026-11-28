package com.connectly.modules.contact.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.connectly.modules.contact.dto.request.CreateContactRequest;
import com.connectly.modules.contact.dto.request.UpdateContactRequest;
import com.connectly.modules.contact.dto.response.ContactDetailResponse;
import com.connectly.modules.contact.dto.response.ContactResponse;

public interface ContactService {
    ContactDetailResponse createContact(String email, CreateContactRequest request);
    Page<ContactResponse> getContacts(String email, Long categoryId, LocalDate birthday, String company, Pageable pageable);
    ContactDetailResponse getContactById(String email, Long id);
    ContactDetailResponse updateContact(String email, Long id, UpdateContactRequest request);
    void deleteContact(String email, Long id);
    Page<ContactResponse> searchContacts(String email, String name, String phone, String searchEmail, String company, Pageable pageable);
}

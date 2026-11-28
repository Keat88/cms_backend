package com.connectly.modules.contact.controller;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.connectly.common.response.ApiResponse;
import com.connectly.modules.contact.dto.request.CreateContactRequest;
import com.connectly.modules.contact.dto.request.UpdateContactRequest;
import com.connectly.modules.contact.dto.response.ContactDetailResponse;
import com.connectly.modules.contact.dto.response.ContactResponse;
import com.connectly.modules.contact.service.ContactService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ContactDetailResponse>> createContact(Authentication authentication,
            @Valid @RequestBody CreateContactRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Contact created successfully",
                contactService.createContact(authentication.getName(), request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ContactResponse>>> getContacts(Authentication authentication,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthday,
            @RequestParam(required = false) String company,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Contacts retrieved successfully",
                contactService.getContacts(authentication.getName(), categoryId, birthday, company, pageable)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<ContactResponse>>> searchContacts(Authentication authentication,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String company,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Contacts retrieved successfully",
                contactService.searchContacts(authentication.getName(), name, phone, email, company, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ContactDetailResponse>> getContactById(Authentication authentication,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Contact retrieved successfully",
                contactService.getContactById(authentication.getName(), id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ContactDetailResponse>> updateContact(Authentication authentication,
            @PathVariable Long id, @Valid @RequestBody UpdateContactRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Contact updated successfully",
                contactService.updateContact(authentication.getName(), id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteContact(Authentication authentication, @PathVariable Long id) {
        contactService.deleteContact(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Contact deleted successfully", null));
    }
}

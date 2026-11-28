package com.connectly.modules.contact.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.connectly.common.response.ApiResponse;
import com.connectly.common.storage.FileStorageService;
import com.connectly.common.storage.StoredFile;
import com.connectly.modules.contact.dto.request.UpdateContactRequest;
import com.connectly.modules.contact.dto.response.ContactDetailResponse;
import com.connectly.modules.contact.service.ContactService;

@RestController
@RequestMapping("/api/contacts")
public class ContactPhotoController {

    private final FileStorageService fileStorageService;
    private final ContactService contactService;

    public ContactPhotoController(FileStorageService fileStorageService, ContactService contactService) {
        this.fileStorageService = fileStorageService;
        this.contactService = contactService;
    }

    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ContactDetailResponse>> upload(Authentication auth, @PathVariable Long id,
            @RequestPart("file") MultipartFile file) {
        StoredFile stored = fileStorageService.store(file, "contacts");
        ContactDetailResponse existing = contactService.getContactById(auth.getName(), id);
        UpdateContactRequest req = new UpdateContactRequest();
        req.setFullName(existing.getFullName());
        req.setPhone(existing.getPhone());
        req.setEmail(existing.getEmail());
        req.setAddress(existing.getAddress());
        req.setBirthday(existing.getBirthday());
        req.setCompany(existing.getCompany());
        req.setDescription(existing.getDescription());
        req.setPhoto(stored.getUrl());
        req.setCategoryIds(existing.getCategories() == null ? null : existing.getCategories().stream().map(c -> c.getId()).collect(java.util.stream.Collectors.toSet()));
        return ResponseEntity.ok(ApiResponse.success("Contact photo uploaded successfully",
                contactService.updateContact(auth.getName(), id, req)));
    }
}

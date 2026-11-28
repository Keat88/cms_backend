package com.connectly.modules.user.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.connectly.common.response.ApiResponse;
import com.connectly.common.storage.FileStorageService;
import com.connectly.common.storage.StoredFile;
import com.connectly.modules.user.dto.response.UserResponse;
import com.connectly.modules.user.service.UserService;

@RestController
@RequestMapping("/api/users/profile")
public class UserProfileImageController {

    private final FileStorageService fileStorageService;
    private final UserService userService;

    public UserProfileImageController(FileStorageService fileStorageService, UserService userService) {
        this.fileStorageService = fileStorageService;
        this.userService = userService;
    }

    @PostMapping(value = "/image/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UserResponse>> upload(Authentication auth, @RequestPart("file") MultipartFile file) {
        StoredFile stored = fileStorageService.store(file, "profiles");
        UserResponse response = userService.updateProfileImage(auth.getName(), stored.getUrl());
        return ResponseEntity.ok(ApiResponse.success("Profile image uploaded successfully", response));
    }
}

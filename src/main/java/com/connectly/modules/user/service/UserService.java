package com.connectly.modules.user.service;

import java.util.List;

import com.connectly.modules.user.dto.request.ChangePasswordRequest;
import com.connectly.modules.user.dto.request.UpdateProfileRequest;
import com.connectly.modules.user.dto.request.UpdateUserStatusRequest;
import com.connectly.modules.user.dto.response.UserResponse;

public interface UserService {
    List<UserResponse> getAllUsers();
    UserResponse getUserById(Long id);
    UserResponse getProfile(String email);
    UserResponse updateProfile(String email, UpdateProfileRequest request);
    void changePassword(String email, ChangePasswordRequest request);
    UserResponse updateProfileImage(String email, String profileImage);
    UserResponse updateUserStatus(Long id, UpdateUserStatusRequest request);
}


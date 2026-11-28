package com.connectly.modules.user.service.impl;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.connectly.common.exception.BadRequestException;
import com.connectly.common.exception.ResourceNotFoundException;
import com.connectly.modules.user.dto.request.ChangePasswordRequest;
import com.connectly.modules.user.dto.request.UpdateProfileRequest;
import com.connectly.modules.user.dto.request.UpdateUserStatusRequest;
import com.connectly.modules.user.dto.response.UserResponse;
import com.connectly.modules.user.entity.User;
import com.connectly.modules.user.mapper.UserMapper;
import com.connectly.modules.user.repository.UserRepository;
import com.connectly.modules.user.service.UserService;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(UserMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return UserMapper.toResponse(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getProfile(String email) {
        return UserMapper.toResponse(findByEmail(email));
    }

    @Override
    public UserResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = findByEmail(email);
        String newEmail = request.getEmail().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(newEmail) && userRepository.existsByEmail(newEmail)) {
            throw new BadRequestException("Email is already in use");
        }
        user.setFullName(request.getFullName().trim());
        user.setEmail(newEmail);
        user.setPhone(request.getPhone());
        return UserMapper.toResponse(userRepository.save(user));
    }

    @Override
    public void changePassword(String email, ChangePasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("New password and confirm password do not match");
        }
        User user = findByEmail(email);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public UserResponse updateProfileImage(String email, String profileImage) {
        User user = findByEmail(email);
        user.setProfileImage(profileImage == null ? null : profileImage.trim());
        return UserMapper.toResponse(userRepository.save(user));
    }

    @Override
    public UserResponse updateUserStatus(Long id, UpdateUserStatusRequest request) {
        User user = findById(id);
        user.setStatus(request.getStatus());
        return UserMapper.toResponse(userRepository.save(user));
    }

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private User findByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}


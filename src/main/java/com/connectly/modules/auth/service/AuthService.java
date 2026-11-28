package com.connectly.modules.auth.service;

import com.connectly.modules.auth.dto.request.LoginRequest;
import com.connectly.modules.auth.dto.request.RefreshTokenRequest;
import com.connectly.modules.auth.dto.request.RegisterRequest;
import com.connectly.modules.auth.dto.response.AuthResponse;
import com.connectly.modules.user.dto.response.UserResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refresh(RefreshTokenRequest request);
    void logout(RefreshTokenRequest request);
    UserResponse me(String email);
}

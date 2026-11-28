package com.connectly.modules.auth.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.connectly.common.enums.Role;
import com.connectly.common.exception.BadRequestException;
import com.connectly.modules.auth.dto.request.RegisterRequest;
import com.connectly.modules.auth.dto.response.AuthResponse;
import com.connectly.modules.auth.entity.RefreshToken;
import com.connectly.modules.auth.repository.RefreshTokenRepository;
import com.connectly.modules.user.entity.User;
import com.connectly.modules.user.repository.UserRepository;
import com.connectly.security.JwtService;

class AuthServiceImplTest {

    UserRepository userRepository = mock(UserRepository.class);
    RefreshTokenRepository refreshTokenRepository = mock(RefreshTokenRepository.class);
    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
    JwtService jwtService = mock(JwtService.class);
    AuthServiceImpl service;

    @BeforeEach
    void setup() {
        service = new AuthServiceImpl(userRepository, refreshTokenRepository, passwordEncoder, authenticationManager, jwtService, 604800000L);
        when(jwtService.generateAccessToken(any(), anyMap())).thenReturn("access");
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(i -> i.getArgument(0));
        when(userRepository.save(any(User.class))).thenAnswer(i -> { User u = i.getArgument(0); if (u.getId() == null) u.setId(1L); return u; });
    }

    @Test
    void registerAlwaysCreatesUserRole() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Test User");
        req.setEmail("test@example.com");
        req.setPassword("Password1");
        req.setConfirmPassword("Password1");
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);

        AuthResponse res = service.register(req);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(Role.USER, captor.getValue().getRole());
        assertNotEquals("Password1", captor.getValue().getPassword());
        assertEquals("access", res.getAccessToken());
        assertNotNull(res.getRefreshToken());
    }

    @Test
    void registerRejectsMismatchedPasswords() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Test");
        req.setEmail("a@b.com");
        req.setPassword("Password1");
        req.setConfirmPassword("Password2");
        assertThrows(BadRequestException.class, () -> service.register(req));
    }
}

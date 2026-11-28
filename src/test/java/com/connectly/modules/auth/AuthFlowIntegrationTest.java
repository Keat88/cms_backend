package com.connectly.modules.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.connectly.modules.auth.repository.RefreshTokenRepository;
import com.connectly.modules.contact.repository.ContactRepository;
import com.connectly.modules.category.repository.CategoryRepository;
import com.connectly.modules.note.repository.NoteRepository;
import com.connectly.modules.user.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthFlowIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired UserRepository userRepository;
    @Autowired ContactRepository contactRepository;
    @Autowired CategoryRepository categoryRepository;
    @Autowired NoteRepository noteRepository;
    @Autowired RefreshTokenRepository refreshTokenRepository;

    @BeforeEach
    void clean() {
        noteRepository.deleteAll(); refreshTokenRepository.deleteAll();
        contactRepository.deleteAll(); categoryRepository.deleteAll(); userRepository.deleteAll();
    }

    @Test
    void registerLoginRefreshMeLogoutFlow() throws Exception {
        String registerBody = "{\"fullName\":\"Jane\",\"email\":\"jane@test.com\",\"password\":\"Password1\",\"confirmPassword\":\"Password1\"}";
        String reg = mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(registerBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.role").value("USER"))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists())
                .andReturn().getResponse().getContentAsString();
        JsonNode regJson = objectMapper.readTree(reg).path("data");
        String refresh = regJson.path("refreshToken").asText();

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + regJson.path("accessToken").asText()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("jane@test.com"));

        String login = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"jane@test.com\",\"password\":\"Password1\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String refresh2 = objectMapper.readTree(login).path("data").path("refreshToken").asText();

        // rotation: old refresh should work once, then be revoked
        String refreshed = mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refresh2 + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists())
                .andReturn().getResponse().getContentAsString();
        String newRefresh = objectMapper.readTree(refreshed).path("data").path("refreshToken").asText();

        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refresh2 + "\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/logout").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + newRefresh + "\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + newRefresh + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidJwtIsRejected() throws Exception {
        mockMvc.perform(get("/api/users/profile").header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isForbidden()); // unauthenticated -> 403 by default in stateless config; acceptable if endpoint protected
    }
}

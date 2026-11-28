package com.connectly.modules.contact;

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
import com.connectly.modules.category.repository.CategoryRepository;
import com.connectly.modules.contact.repository.ContactRepository;
import com.connectly.modules.note.repository.NoteRepository;
import com.connectly.modules.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ContactCrudIntegrationTest {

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

    private String registerAndGetToken(String email) throws Exception {
        String body = "{\"fullName\":\"U\",\"email\":\"" + email + "\",\"password\":\"Password1\",\"confirmPassword\":\"Password1\"}";
        String res = mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(res).path("data").path("accessToken").asText();
    }

    @Test
    void userCanCrudOwnContact() throws Exception {
        String token = registerAndGetToken("u@test.com");
        String created = mockMvc.perform(post("/api/contacts").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"John\",\"phone\":\"123\",\"email\":\"j@c.com\",\"company\":\"Acme\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.fullName").value("John"))
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(created).path("data").path("id").asLong();

        mockMvc.perform(get("/api/contacts/{id}", id).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.email").value("j@c.com"));

        mockMvc.perform(put("/api/contacts/{id}", id).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"John Updated\",\"company\":\"NewCo\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.fullName").value("John Updated"));

        mockMvc.perform(get("/api/contacts/search?name=John").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].id").value(id));

        mockMvc.perform(delete("/api/contacts/{id}", id).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/contacts/{id}", id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}

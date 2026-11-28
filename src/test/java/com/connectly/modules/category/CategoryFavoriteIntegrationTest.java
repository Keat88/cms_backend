package com.connectly.modules.category;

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
class CategoryFavoriteIntegrationTest {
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

    private String token(String email) throws Exception {
        String body = "{\"fullName\":\"U\",\"email\":\"" + email + "\",\"password\":\"Password1\",\"confirmPassword\":\"Password1\"}";
        String res = mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(res).path("data").path("accessToken").asText();
    }

    @Test
    void categoryAndFavoriteFlow() throws Exception {
        String t = token("cf@test.com");
        String cat = mockMvc.perform(post("/api/categories").header("Authorization","Bearer "+t)
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Family\",\"description\":\"d\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long catId = objectMapper.readTree(cat).path("data").path("id").asLong();

        mockMvc.perform(post("/api/categories").header("Authorization","Bearer "+t)
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Family\"}"))
                .andExpect(status().isBadRequest());

        String contact = mockMvc.perform(post("/api/contacts").header("Authorization","Bearer "+t)
                .contentType(MediaType.APPLICATION_JSON).content("{\"fullName\":\"C\",\"categoryIds\":["+catId+"]}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long contactId = objectMapper.readTree(contact).path("data").path("id").asLong();

        mockMvc.perform(post("/api/favorites/{id}", contactId).header("Authorization","Bearer "+t))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/favorites/{id}", contactId).header("Authorization","Bearer "+t))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/favorites").header("Authorization","Bearer "+t))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].contact.id").value(contactId));
        mockMvc.perform(delete("/api/favorites/{id}", contactId).header("Authorization","Bearer "+t))
                .andExpect(status().isOk());
    }
}

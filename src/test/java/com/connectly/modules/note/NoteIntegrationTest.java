package com.connectly.modules.note;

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
class NoteIntegrationTest {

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
    void userCanManageOwnContactNotes() throws Exception {
        String t = token("n@test.com");
        String contactRes = mockMvc.perform(post("/api/contacts").header("Authorization","Bearer "+t)
                .contentType(MediaType.APPLICATION_JSON).content("{\"fullName\":\"C\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long contactId = objectMapper.readTree(contactRes).path("data").path("id").asLong();

        String noteRes = mockMvc.perform(post("/api/contacts/{id}/notes", contactId).header("Authorization","Bearer "+t)
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"T\",\"content\":\"Body\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long noteId = objectMapper.readTree(noteRes).path("data").path("id").asLong();

        mockMvc.perform(get("/api/contacts/{id}/notes", contactId).header("Authorization","Bearer "+t))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(noteId));

        mockMvc.perform(put("/api/notes/{id}", noteId).header("Authorization","Bearer "+t)
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"T2\",\"content\":\"Body2\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.title").value("T2"));

        mockMvc.perform(delete("/api/notes/{id}", noteId).header("Authorization","Bearer "+t))
                .andExpect(status().isOk());
    }
}

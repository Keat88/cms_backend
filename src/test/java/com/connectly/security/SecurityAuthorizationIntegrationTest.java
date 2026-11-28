package com.connectly.security;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.connectly.common.enums.Role;
import com.connectly.common.enums.UserStatus;
import com.connectly.modules.category.entity.Category;
import com.connectly.modules.category.repository.CategoryRepository;
import com.connectly.modules.contact.entity.Contact;
import com.connectly.modules.contact.repository.ContactRepository;
import com.connectly.modules.note.entity.Note;
import com.connectly.modules.note.repository.NoteRepository;
import com.connectly.modules.user.entity.User;
import com.connectly.modules.user.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityAuthorizationIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired UserRepository userRepository;
    @Autowired ContactRepository contactRepository;
    @Autowired CategoryRepository categoryRepository;
    @Autowired NoteRepository noteRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired com.connectly.modules.auth.repository.RefreshTokenRepository refreshTokenRepository;

    Long userAId; Long userBId; Long adminId;
    Long contactBId; Long categoryBId; Long noteBId;

    @BeforeEach
    void setUp() {
        noteRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        contactRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        User userA = saveUser("User A", "a@test.com", Role.USER);
        User userB = saveUser("User B", "b@test.com", Role.USER);
        User admin = saveUser("Admin", "admin@test.com", Role.ADMIN);
        userAId = userA.getId(); userBId = userB.getId(); adminId = admin.getId();

        Category catB = new Category();
        catB.setUser(userB); catB.setName("B Cat"); catB.setDescription("d");
        categoryBId = categoryRepository.save(catB).getId();

        Contact contactB = new Contact();
        contactB.setUser(userB); contactB.setFullName("B Contact"); contactB.setPhone("123");
        contactB.setEmail("bc@test.com"); contactB.setBirthday(LocalDate.of(1990,1,1));
        contactB.getCategories().add(catB);
        contactB = contactRepository.save(contactB);
        contactBId = contactB.getId();

        Note noteB = new Note();
        noteB.setContact(contactB); noteB.setTitle("Secret"); noteB.setContent("note");
        noteBId = noteRepository.save(noteB).getId();
    }

    private User saveUser(String name, String email, Role role) {
        User u = new User();
        u.setFullName(name); u.setEmail(email); u.setPassword(passwordEncoder.encode("Password1"));
        u.setRole(role); u.setStatus(UserStatus.ACTIVE);
        return userRepository.save(u);
    }

    private String login(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"Password1\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.path("data").path("accessToken").asText();
    }

    @Test
    void userACannotViewUserBContact() throws Exception {
        String tokenA = login("a@test.com");
        mockMvc.perform(get("/api/contacts/{id}", contactBId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNotFound());
    }

    @Test
    void userACannotUpdateUserBContact() throws Exception {
        String tokenA = login("a@test.com");
        mockMvc.perform(put("/api/contacts/{id}", contactBId)
                .header("Authorization", "Bearer " + tokenA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"Hacked\",\"phone\":\"1\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void userACannotDeleteUserBContact() throws Exception {
        String tokenA = login("a@test.com");
        mockMvc.perform(delete("/api/contacts/{id}", contactBId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNotFound());
    }

    @Test
    void userCannotAssignAnotherUsersCategory() throws Exception {
        String tokenA = login("a@test.com");
        mockMvc.perform(post("/api/contacts")
                .header("Authorization", "Bearer " + tokenA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"Mine\",\"categoryIds\":[" + categoryBId + "]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void userCannotAccessAnotherUsersNotes() throws Exception {
        String tokenA = login("a@test.com");
        mockMvc.perform(get("/api/notes/{id}", noteBId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/contacts/{id}/notes", contactBId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNotFound());
    }

    @Test
    void adminCanViewAllContacts() throws Exception {
        String adminToken = login("admin@test.com");
        mockMvc.perform(get("/api/contacts").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[*].id", hasItem(contactBId.intValue())));
    }

    @Test
    void adminCannotModifyContacts() throws Exception {
        String adminToken = login("admin@test.com");
        mockMvc.perform(post("/api/contacts")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"Nope\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/contacts/{id}", contactBId)
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"Nope\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/contacts/{id}", contactBId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void userCannotAccessAdminEndpoints() throws Exception {
        String tokenA = login("a@test.com");
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/dashboard").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isForbidden());
    }

    @Test
    void publicRegistrationCannotCreateAdmin() throws Exception {
        // Even if client tries to inject role, RegisterRequest has no role field; server assigns USER.
        String body = "{\"fullName\":\"Hacker\",\"email\":\"h@test.com\",\"password\":\"Password1\",\"confirmPassword\":\"Password1\",\"role\":\"ADMIN\"}";
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.role").value("USER"));
        User saved = userRepository.findByEmail("h@test.com").orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals(Role.USER, saved.getRole());
    }

    @Test
    void revokedRefreshTokenCannotBeReused() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"a@test.com\",\"password\":\"Password1\"}"))
                .andExpect(status().isOk()).andReturn();
        String refresh = objectMapper.readTree(login.getResponse().getContentAsString()).path("data").path("refreshToken").asText();

        mockMvc.perform(post("/api/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isUnauthorized());
    }
}

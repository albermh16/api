package com.gestion.eventos.api.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.eventos.api.domain.User;
import com.gestion.eventos.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class SecurityAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void unauthenticatedRequestsCannotReadEvents() throws Exception {
        mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "regular-user", roles = "USER")
    void regularUsersCanReadEventsAndReceiveStablePageShape() throws Exception {
        mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page.size").value(10))
                .andExpect(jsonPath("$.page.number").value(0));
    }

    @Test
    @WithMockUser(username = "regular-user", roles = "USER")
    void regularUsersCannotDeleteEvents() throws Exception {
        mockMvc.perform(delete("/api/v1/events/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "regular-user", roles = "USER")
    void regularUsersCannotCreateCategories() throws Exception {
        mockMvc.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Unauthorized category",
                                  "description": "Should not be created"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "regular-user", roles = "USER")
    void regularUsersCannotCreateSpeakers() throws Exception {
        mockMvc.perform(post("/api/v1/speakers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Unauthorized speaker",
                                  "email": "unauthorized@example.com",
                                  "bio": "Should not be created"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void validLoginReturnsJwtThatCanAccessProtectedEndpoint() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "admin",
                                  "password": "admin1234"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();

        JsonNode response = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String token = response.path("accessToken").asText();
        assertNotNull(token);
        mockMvc.perform(get("/api/v1/events")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void invalidBearerTokenCannotAccessProtectedEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/events")
                        .header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginRejectsBlankCredentials() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": " ",
                                  "password": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registrationRejectsInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "ab",
                                  "password": "123",
                                  "email": "not-an-email",
                                  "name": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void publicRegistrationCannotAssignAdminRole() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "register-check",
                                  "password": "secure123",
                                  "email": "register-check@example.com",
                                  "name": "Registration Check",
                                  "roles": ["ROLE_ADMIN"]
                                }
                                """))
                .andExpect(status().isCreated());

        User registeredUser = userRepository.findByUsername("register-check")
                .orElseThrow();

        Set<String> assignedRoles = registeredUser.getRoles().stream()
                .map(role -> role.getName())
                .collect(Collectors.toSet());

        assertEquals(Set.of("ROLE_USER"), assignedRoles);
        assertNotEquals("secure123", registeredUser.getPassword());
    }
}

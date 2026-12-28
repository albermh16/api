package com.gestion.eventos.api.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import com.gestion.eventos.api.domain.User;
import com.gestion.eventos.api.repository.UserRepository;
import java.util.Set;
import java.util.stream.Collectors;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class SecurityAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    void unauthenticatedRequestsCannotReadEvents() throws Exception {
        mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "regular-user", roles = "USER")
    void regularUsersCanReadEvents() throws Exception {
        mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "regular-user", roles = "USER")
    void regularUsersCannotDeleteEvents() throws Exception {
        mockMvc.perform(delete("/api/v1/events/1"))
                .andExpect(status().isForbidden());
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
                        .contentType("application/json")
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
                        .contentType("application/json")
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
                        .contentType("application/json")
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

        org.junit.jupiter.api.Assertions.assertEquals(Set.of("ROLE_USER"), assignedRoles);
        org.junit.jupiter.api.Assertions.assertNotEquals("secure123", registeredUser.getPassword());
    }
}


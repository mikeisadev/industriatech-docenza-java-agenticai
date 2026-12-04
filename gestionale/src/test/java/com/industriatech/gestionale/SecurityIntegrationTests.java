package com.industriatech.gestionale;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import com.industriatech.gestionale.entity.User;
import com.industriatech.gestionale.repository.UserPermissionRepository;
import com.industriatech.gestionale.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserPermissionRepository userPermissionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    @Transactional
    void clearAccounts() {
        userPermissionRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void publicRegistrationCreatesPendingAccountWithEncodedPassword() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstname": "Demo",
                                  "lastname": "Editor",
                                  "email": "editor@example.test",
                                  "password": "un-password-demo-123"
                                }
                                """))
                .andExpect(status().isAccepted());

        User user = userRepository.findByEmailIgnoreCase("editor@example.test").orElseThrow();
        assertThat(user.getAccountStatus()).isEqualTo(User.AccountStatus.PENDING);
        assertThat(user.getRole()).isEqualTo(User.Role.EDITOR);
        assertThat(passwordEncoder.matches("un-password-demo-123", user.getPassword())).isTrue();
        assertThat(user.getPassword()).isNotEqualTo("un-password-demo-123");
    }

    @Test
    void activeUserCanLoginAndReuseTheSession() throws Exception {
        userRepository.save(User.create(
                "Active",
                "Editor",
                "active@example.test",
                passwordEncoder.encode("valid-demo-password"),
                User.Role.EDITOR,
                User.AccountStatus.ACTIVE));

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "active@example.test",
                                  "password": "valid-demo-password"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("active@example.test"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("active@example.test"));
    }

    @Test
    void actuatorHealthIsAvailableForComposeReadinessChecks() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void unauthenticatedRequestsCannotReadErpOrManageAccounts() throws Exception {
        mockMvc.perform(get("/api/clienti"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void publicRegistrationRequiresCsrfProtection() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstname": "Demo",
                                  "lastname": "Editor",
                                  "email": "editor@example.test",
                                  "password": "un-password-demo-123"
                                }
                                """))
                .andExpect(status().isForbidden());

        assertThat(userRepository.count()).isZero();
    }
}

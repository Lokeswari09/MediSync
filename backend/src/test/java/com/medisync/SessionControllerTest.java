package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sessionRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/session"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void sessionRejectsInvalidCredentials() throws Exception {
        mockMvc.perform(get("/api/session")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.basicHeader("admin", "wrong-password")))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void sessionReturnsAuthenticatedUsername() throws Exception {
        mockMvc.perform(get("/api/session")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value("admin"));
    }

    @Test
    void protectedEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/patients"))
            .andExpect(status().isUnauthorized());
    }
}

package com.medisync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Positive;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GlobalExceptionHandlerTest {

    private static final String ADMIN_AUTH = "Basic " + Base64.getEncoder()
        .encodeToString("admin:test-admin-password".getBytes(StandardCharsets.UTF_8));

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GlobalExceptionHandler handler;

    @Test
    void returnsFieldErrorsOnInvalidPatientPayload() throws Exception {
        mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, ADMIN_AUTH)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"email\":\"not-an-email\",\"phone\":\"\",\"bloodGroup\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.fieldErrors.name").isNotEmpty())
            .andExpect(jsonPath("$.fieldErrors.email").isNotEmpty());
    }

    @Test
    void returnsStructuredErrorOnNotFound() throws Exception {
        mockMvc.perform(get("/api/patients/999999")
                .header(HttpHeaders.AUTHORIZATION, ADMIN_AUTH))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.path").value("/api/patients/999999"));
    }

    @Test
    void returnsStructuredErrorOnMalformedJson() throws Exception {
        mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, ADMIN_AUTH)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{broken-json"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Malformed JSON request"))
            .andExpect(jsonPath("$.requestId").isNotEmpty());
    }

    @Test
    void mapsConstraintViolationsToFieldErrors() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        Set<ConstraintViolation<Sample>> violations = validator.validate(new Sample(-1L));
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/samples");

        var response = handler.handleConstraintViolation(
            new ConstraintViolationException(violations), request);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody().fieldErrors()).containsKey("id");
    }

    private static final class Sample {
        @Positive
        private final Long id;

        private Sample(Long id) {
            this.id = id;
        }
    }
}

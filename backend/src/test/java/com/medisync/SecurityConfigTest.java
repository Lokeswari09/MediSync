package com.medisync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetailsService;

class SecurityConfigTest {

    private final SecurityConfig config = new SecurityConfig();

    @Test
    void rejectsAdminPasswordShorterThanTwelveCharacters() {
        assertThatThrownBy(() -> config.users("short-pass", config.passwordEncoder()))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("at least 12 characters");
    }

    @Test
    void createsAdminUserForStrongPassword() {
        UserDetailsService users = config.users("a-strong-password", config.passwordEncoder());

        assertThat(users.loadUserByUsername("admin").getAuthorities())
            .extracting("authority")
            .containsExactly("ROLE_ADMIN");
    }
}

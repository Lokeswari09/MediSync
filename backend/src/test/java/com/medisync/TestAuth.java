package com.medisync;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

final class TestAuth {

    private TestAuth() {
    }

    static String basicHeader(String username, String password) {
        String token = Base64.getEncoder()
            .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
        return "Basic " + token;
    }

    static String adminHeader() {
        return basicHeader("admin", "test-admin-password");
    }
}

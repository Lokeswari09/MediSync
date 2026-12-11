package com.medisync;

import java.security.Principal;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SessionController {

    @GetMapping("/api/session")
    public Map<String, String> session(Principal user) {
        return Map.of("username", user.getName());
    }
}

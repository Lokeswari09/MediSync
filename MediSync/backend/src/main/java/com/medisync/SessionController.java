package com.medisync;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.Map;
@RestController
public class SessionController {
 @GetMapping("/api/session") public Map<String,String> session(Principal user) { return Map.of("username",user.getName()); }
}

package com.example.beautysalon.controller;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import com.example.beautysalon.security.CustomUserDetails;
@RestController
@RequestMapping("/web")
public class WebSessionController {
    @GetMapping("/csrf") public Map<String,String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken(), "headerName", token.getHeaderName());
    }
    @GetMapping("/me") public Map<String,String> me(@AuthenticationPrincipal CustomUserDetails user) {
        return Map.of("username", user.getUsername(), "role", user.getAuthorities().iterator().next().getAuthority().substring(5));
    }
}

package com.glms.controller.auth;

import com.glms.dto.auth.CurrentUserResponse;
import com.glms.dto.auth.LoginRequest;
import com.glms.dto.auth.LoginResponse;
import com.glms.service.auth.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public CurrentUserResponse currentUser(Authentication authentication) {
        List<String> authorities = authentication.getAuthorities().stream()
            .map(a -> a.getAuthority()).toList();
        List<String> roles = authorities.stream().filter(a -> a.startsWith("ROLE_"))
            .map(a -> a.substring(5)).toList();
        List<String> modules = authorities.stream().filter(a -> a.startsWith("MODULE_"))
            .map(a -> a.substring(7)).toList();
        return new CurrentUserResponse(authentication.getName(), roles, modules);
    }
}

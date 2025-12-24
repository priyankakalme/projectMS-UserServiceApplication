package com.UserServiceApplication.controller;

import com.UserServiceApplication.entity.UserAccount;
import com.UserServiceApplication.service.AuthService;
import com.UserServiceApplication.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// controller/AuthController.java
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {


    private final AuthService authService;
    private final TokenService tokenService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> req) {
        String email = req.getOrDefault("email", null);
        String phone = req.getOrDefault("phone", null);
        String password = req.getOrDefault("password", null);
        UserAccount ua = authService.registerLocal(email, phone, password);
        // Normally login handled by IdP; optionally issue app tokens
        String access = tokenService.issueAccessToken(ua.getId(), ua.getRoles());
        String refresh = tokenService.issueRefreshToken(ua.getId());
        return ResponseEntity.ok(Map.of("userId", ua.getId(), "accessToken", access, "refreshToken", refresh));
    }

    @PostMapping("/social-register")
    public ResponseEntity<?> socialRegister(@RequestBody Map<String, String> req) {
        String email = req.get("email"); String provider = req.get("provider");
        UserAccount ua = authService.registerSocial(email, provider);
        return ResponseEntity.ok(Map.of("userId", ua.getId()));
    }

    @PostMapping("/mfa")
    public ResponseEntity<?> setMfa(@AuthenticationPrincipal Jwt jwt, @RequestParam boolean enable) {
        authService.enableMfa(jwt.getSubject(), enable);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/password-reset/request")
    public ResponseEntity<?> resetRequest(@RequestBody Map<String, String> req) {
        authService.requestPasswordReset(req.get("email"));
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/password-reset/confirm")
    public ResponseEntity<?> resetConfirm(@RequestBody Map<String, String> req) {
        authService.confirmPasswordReset(req.get("token"), req.get("newPassword"));
        return ResponseEntity.noContent().build();
    }
}

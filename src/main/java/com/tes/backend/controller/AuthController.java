package com.tes.backend.controller;

import com.tes.backend.dto.AuthResponse;
import com.tes.backend.dto.LoginRequest;
import com.tes.backend.dto.RegisterRequest;
import com.tes.backend.dto.UserResponse;
import com.tes.backend.security.SecurityUtils;
import com.tes.backend.security.UserPrincipal;
import com.tes.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Registrasi, login, dan info user yang sedang login")
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    @Operation(summary = "Registrasi user baru (role default USER)")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login dan dapatkan JWT token")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Profil user yang sedang login")
    public UserResponse me() {
        UserPrincipal principal = SecurityUtils.currentUser();
        return new UserResponse(principal.getId(), principal.getNama(), principal.getEmail(), principal.getRole(), null);
    }
}

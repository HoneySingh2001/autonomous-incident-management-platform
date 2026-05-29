package com.example.Autonomous.Incident.Management.Platform.controller;

import com.example.Autonomous.Incident.Management.Platform.dto.AuthRequest;
import com.example.Autonomous.Incident.Management.Platform.dto.AuthResponse;
import com.example.Autonomous.Incident.Management.Platform.dto.RegisterRequest;
import com.example.Autonomous.Incident.Management.Platform.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
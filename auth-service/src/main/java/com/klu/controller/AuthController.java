
package com.klu.controller;

import com.klu.dto.LoginRequest;
import com.klu.dto.RegisterRequest;
import com.klu.dto.AdminSetupRequest;
import com.klu.dto.CreateDriverRequest;
import com.klu.service.AuthService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Passenger Registration
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody RegisterRequest request) {

        return ResponseEntity.ok(
                authService.register(request)
        );
    }

    // Login for Passenger, Admin and Driver
    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    // Initial Admin Setup
    @PostMapping("/setup-admin")
    public ResponseEntity<String> setupAdmin(
            @RequestBody AdminSetupRequest request) {

        return ResponseEntity.ok(
                authService.setupAdmin(request)
        );
    }

    // Admin Creates Driver Account
    @PostMapping("/create-driver")
    public ResponseEntity<String> createDriver(
            @RequestBody CreateDriverRequest request) {

        return ResponseEntity.ok(
                authService.createDriver(request)
        );
    }
}

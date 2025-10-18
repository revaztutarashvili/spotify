package com.revaztutarashvili.spotify.controller;

import com.revaztutarashvili.spotify.dto.request.ArtistRegistrationRequest;
import com.revaztutarashvili.spotify.dto.request.EmailVerificationRequest;
import com.revaztutarashvili.spotify.dto.request.LoginRequest;
import com.revaztutarashvili.spotify.dto.request.UserRegistrationRequest;
import com.revaztutarashvili.spotify.dto.response.LoginResponse;
import com.revaztutarashvili.spotify.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register/user")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegistrationRequest registrationRequest) {
        return ResponseEntity.ok(authService.registerUser(registrationRequest));
    }

    @PostMapping("/register/artist")
    public ResponseEntity<?> registerArtist(@Valid @RequestBody ArtistRegistrationRequest registrationRequest) {
        return ResponseEntity.ok(authService.registerArtist(registrationRequest));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@Valid @RequestBody EmailVerificationRequest verificationRequest) {
        return ResponseEntity.ok(authService.verifyEmail(verificationRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.loginUser(loginRequest));
    }
}
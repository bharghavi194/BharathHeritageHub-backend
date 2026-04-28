package com.bharat.heritagehub.controller;

import com.bharat.heritagehub.dto.ApiDtos;
import com.bharat.heritagehub.entity.Role;
import com.bharat.heritagehub.entity.User;
import com.bharat.heritagehub.repository.UserRepository;
import com.bharat.heritagehub.service.AuthContextService;
import com.bharat.heritagehub.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthContextService authContextService;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
                          AuthContextService authContextService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authContextService = authContextService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody ApiDtos.RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already exists"));
        }

        Role role;
        try {
            role = request.role() == null ? Role.ENTHUSIAST : Role.fromFrontendValue(request.role());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid role"));
        }

        User user = new User();
        user.setName((request.name() == null || request.name().isBlank())
                ? request.email().split("@")[0]
                : request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(role);

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved);

        ApiDtos.UserResponse userResponse = ApiDtos.UserResponse.of(saved.getId(), saved.getName(), saved.getRole(), saved.getEmail());
        return ResponseEntity.ok(new ApiDtos.AuthResponse(token, userResponse));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody ApiDtos.LoginRequest request) {
        Role role;
        try {
            role = Role.fromFrontendValue(request.role());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
        }

        return userRepository.findByEmailAndRole(request.email(), role)
                .filter(user -> passwordEncoder.matches(request.password(), user.getPassword()))
                .<ResponseEntity<?>>map(user -> {
                    String token = jwtService.generateToken(user);
                    ApiDtos.UserResponse userResponse = ApiDtos.UserResponse.of(user.getId(), user.getName(), user.getRole(), user.getEmail());
                    return ResponseEntity.ok(new ApiDtos.AuthResponse(token, userResponse));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid credentials")));
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ApiDtos.ChangePasswordRequest request,
                                            Authentication authentication) {
        Long userId = authContextService.getUserId(authentication);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("success", true, "message", "Password updated successfully"));
    }
}

package com.ids.controller;

import com.ids.model.UserEntity;
import com.ids.repository.UserRepository;
import com.ids.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder,
                          AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public static record RegisterRequest(@Email String email, @NotBlank String password, String name) {}
    public static record LoginRequest(@Email String email, @NotBlank String password) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        Optional<UserEntity> existing = userRepository.findByEmail(req.email());
        if (existing.isPresent()) return ResponseEntity.badRequest().body(Map.of("error", "Email already registered"));
        UserEntity user = new UserEntity();
        user.setEmail(req.email());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setName(req.name());
        user.setProvider("local");
        user.setRoles(Set.of("USER"));
        userRepository.save(user);
        String token = jwtService.generate(user.getEmail(), Map.of("name", Optional.ofNullable(user.getName()).orElse("")));
        return ResponseEntity.ok(Map.of("token", token));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        if (!auth.isAuthenticated()) return ResponseEntity.status(401).build();
        UserEntity user = userRepository.findByEmail(req.email()).orElseThrow();
        String token = jwtService.generate(user.getEmail(), Map.of("name", Optional.ofNullable(user.getName()).orElse("")));
        return ResponseEntity.ok(Map.of("token", token));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null) return ResponseEntity.status(401).build();
        String email = authentication.getName();
        UserEntity user = userRepository.findByEmail(email).orElse(null);
        return ResponseEntity.ok(Map.of(
                "email", email,
                "name", user == null ? "" : Optional.ofNullable(user.getName()).orElse(""),
                "roles", user == null || user.getRoles() == null ? Set.of() : user.getRoles()
        ));
    }
}

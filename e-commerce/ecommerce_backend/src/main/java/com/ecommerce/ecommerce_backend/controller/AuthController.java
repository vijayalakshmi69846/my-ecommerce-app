package com.ecommerce.ecommerce_backend.controller;

import com.ecommerce.ecommerce_backend.dto.SignupRequest;
import com.ecommerce.ecommerce_backend.model.User;
import com.ecommerce.ecommerce_backend.repository.UserRepository;
import com.ecommerce.ecommerce_backend.security.JwtUtil;
import com.ecommerce.ecommerce_backend.util.PasswordUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final PasswordUtil passwordUtil; // New dependency

    @Autowired
    public AuthController(UserRepository userRepository, AuthenticationManager authenticationManager, JwtUtil jwtUtil, PasswordUtil passwordUtil) {
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.passwordUtil = passwordUtil; // Initialize the new dependency
    }

    /**
     * Endpoint for user registration (signup).
     *
     * @param request The signup request containing user details.
     * @return A ResponseEntity with a success message or an error.
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Email already exists"));
        }
        try {
            // Use the injected PasswordUtil instance to call its methods.
            String salt = passwordUtil.getSalt();
            String hash = passwordUtil.hashPassword(request.getPassword(), salt);

            User user = new User();
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setDob(request.getDob());
            user.setEmail(request.getEmail());
            user.setPasswordHash(hash);
            user.setSalt(salt);
            userRepository.save(user);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "User registered successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Server error during registration"));
        }
    }

    /**
     * Endpoint for user sign-in.
     *
     * @param payload The sign-in request containing email and password.
     * @return A ResponseEntity with a JWT token on success or an error message.
     */
    @PostMapping("/signin")
    public ResponseEntity<?> signin(@RequestBody Map<String, String> payload) {
        try {
            // The AuthenticationManager now uses our CustomAuthenticationProvider
            // to validate the user credentials with your existing hashing logic.
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(payload.get("email"), payload.get("password"))
            );

            // If authentication is successful, generate a JWT token.
            String email = authentication.getName();
            String token = jwtUtil.generateToken(email);

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("message", "Login successful");
            return ResponseEntity.ok(response);
        } catch (AuthenticationException e) {
            // Handles authentication failures (e.g., wrong password, user not found).
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid credentials"));
        }
    }
}
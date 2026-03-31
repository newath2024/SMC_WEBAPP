package com.tradejournal.auth.controller;

import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.service.AuthService;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.shared.security.JwtAuthFilter;
import com.tradejournal.shared.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST API for authentication using JWT.
 *
 * Public endpoints (no JWT required):
 *   POST /api/auth/login    — returns { token, user }
 *   POST /api/auth/register — returns { token, user }
 *
 * Protected endpoints (Bearer token required):
 *   POST /api/auth/logout   — stateless, client discards token
 *   GET  /api/auth/me       — returns current user info
 */
@RestController
@RequestMapping("/api/auth")
public class ApiAuthController {

    private final AuthService authService;
    private final UserService userService;
    private final JwtUtil jwtUtil;

    public ApiAuthController(AuthService authService, UserService userService, JwtUtil jwtUtil) {
        this.authService = authService;
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload) {
        String usernameOrEmail = payload.get("usernameOrEmail");
        String password = payload.get("password");

        try {
            User user = authService.login(usernameOrEmail, password);
            return ResponseEntity.ok(buildAuthResponse(user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String email = payload.get("email");
        String password = payload.get("password");

        try {
            User user = authService.register(username, email, password);
            return ResponseEntity.ok(buildAuthResponse(user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            jwtUtil.revokeToken(token);
        }
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpServletRequest request) {
        User currentUser = JwtAuthFilter.getAuthenticatedUser(request);
        if (currentUser != null) {
            return ResponseEntity.ok(buildUserResponse(currentUser));
        }
        return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
    }

    // ----- private helpers -----

    private Map<String, Object> buildAuthResponse(User user) {
        String token = jwtUtil.generateToken(user.getId());
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", buildUserResponse(user));
        return response;
    }

    private Map<String, Object> buildUserResponse(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("email", user.getEmail());
        map.put("role", userService.isAdmin(user) ? "ADMIN" : "USER");
        map.put("planType", user.getPlanType() != null ? user.getPlanType().name() : "STANDARD");
        return map;
    }
}

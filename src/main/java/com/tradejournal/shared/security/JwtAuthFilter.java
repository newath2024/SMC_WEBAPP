package com.tradejournal.shared.security;

import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Intercepts every HTTP request, reads the "Authorization: Bearer <token>" header,
 * validates the JWT, and stores the resolved User in the request attribute
 * "authenticatedUser" for controllers to access.
 *
 * Public paths (login, register, webhooks) are skipped.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    public static final String USER_ATTRIBUTE = "authenticatedUser";

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public JwtAuthFilter(JwtUtil jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        String method = request.getMethod();

        // Always allow OPTIONS (CORS preflight)
        if ("OPTIONS".equalsIgnoreCase(method)) return true;

        // Public endpoints that do not require authentication
        return path.equals("/api/auth/login")
                || path.equals("/api/auth/register")
                || path.equals("/api/auth/forgot-password")
                || path.equals("/api/auth/reset-password")
                || path.startsWith("/webhooks/")
                || path.startsWith("/uploads/")
                || path.startsWith("/actuator/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            // No token — allow filter chain to continue; controllers will return 401
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);

        // Reject revoked tokens immediately
        if (jwtUtil.isTokenRevoked(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        String userId = jwtUtil.getUserIdFromToken(token);

        if (userId != null) {
            userRepository.findById(userId).ifPresent(user ->
                    request.setAttribute(USER_ATTRIBUTE, user));
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Convenience method for controllers to retrieve the authenticated user.
     * Returns null if no valid JWT was provided.
     */
    public static User getAuthenticatedUser(HttpServletRequest request) {
        Object attr = request.getAttribute(USER_ATTRIBUTE);
        return attr instanceof User user ? user : null;
    }
}

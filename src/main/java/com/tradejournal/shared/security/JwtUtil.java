package com.tradejournal.shared.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    private final SecretKey secretKey;
    private final long expirationMs;

    /**
     * In-memory token blacklist. Key = jti, Value = expiry Instant.
     * Tokens in this map are considered revoked regardless of their JWT expiry.
     */
    private final ConcurrentHashMap<String, Instant> revokedTokens = new ConcurrentHashMap<>();

    /** Background thread that purges expired blacklist entries. */
    private final ScheduledExecutorService cleanupScheduler = Executors.newSingleThreadScheduledExecutor(
            r -> {
                Thread t = new Thread(r, "jwt-blacklist-cleanup");
                t.setDaemon(true);
                return t;
            }
    );

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms:86400000}") long expirationMs
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    @PostConstruct
    public void init() {
        // Periodically clean up expired entries from the blacklist so the map
        // does not grow unbounded over time.
        cleanupScheduler.scheduleAtFixedRate(
                this::purgeExpired,
                5, 5, TimeUnit.MINUTES
        );
        log.info("JwtUtil initialized — expiration={}ms", expirationMs);
    }

    @PreDestroy
    public void shutdown() {
        cleanupScheduler.shutdown();
    }

    /**
     * Generate a JWT token with the given userId as the subject.
     * Includes a unique jti (JWT ID) for revocation support.
     */
    public String generateToken(String userId) {
        return generateToken(userId, UUID.randomUUID().toString());
    }

    /**
     * Generate a JWT token with an explicit jti.
     * @param userId  the subject claim (user ID)
     * @param jti     the JWT ID claim (used for revocation)
     */
    public String generateToken(String userId, String jti) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .id(jti)
                .subject(userId)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();
    }

    /**
     * Extract userId (subject) from a valid token.
     * Returns null if the token is invalid, expired, or revoked.
     */
    public String getUserIdFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.getSubject();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Extract the jti (JWT ID) from a token.
     * Returns null if the token cannot be parsed.
     */
    public String getJtiFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.getId();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Extract the expiration Date from a token.
     * Returns null if the token cannot be parsed.
     */
    public Date getExpirationFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.getExpiration();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Returns true if the token is valid, non-expired, and NOT revoked.
     */
    public boolean isTokenValid(String token) {
        return getUserIdFromToken(token) != null && !isTokenRevoked(token);
    }

    /**
     * Returns true if the given token's jti is in the revocation blacklist.
     */
    public boolean isTokenRevoked(String token) {
        String jti = getJtiFromToken(token);
        if (jti == null) return true; // treat unparseable tokens as revoked
        Instant expiry = revokedTokens.get(jti);
        return expiry != null && Instant.now().isBefore(expiry);
    }

    /**
     * Revoke a token by adding its jti to the blacklist.
     * The entry expires automatically at the token's natural expiry time
     * so the map does not hold stale entries indefinitely.
     *
     * @param token the raw JWT string (must be a valid, parseable token)
     */
    public void revokeToken(String token) {
        String jti = getJtiFromToken(token);
        if (jti == null) {
            log.warn("Cannot revoke token — could not parse jti");
            return;
        }

        Date expiry = getExpirationFromToken(token);
        if (expiry == null) {
            // If we can't determine expiry, keep it revoked for the default duration
            revokedTokens.put(jti, Instant.now().plusMillis(expirationMs));
        } else {
            // Blacklist until the token would naturally expire
            revokedTokens.put(jti, expiry.toInstant());
        }

        log.info("Token revoked — jti={}, expiresAt={}", jti,
                expiry != null ? expiry.toInstant() : "default");
    }

    /**
     * Remove expired entries from the revocation blacklist.
     * Called periodically by the cleanup scheduler.
     */
    private void purgeExpired() {
        Instant now = Instant.now();
        revokedTokens.entrySet().removeIf(entry -> now.isAfter(entry.getValue()));
        log.debug("Blacklist purged — {} entries remaining", revokedTokens.size());
    }

    /**
     * Returns the number of currently blacklisted tokens (for monitoring/debugging).
     */
    public int getRevokedTokenCount() {
        return revokedTokens.size();
    }
}

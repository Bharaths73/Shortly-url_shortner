package com.urlshortner.shortly.Auth.service;

import com.urlshortner.shortly.Auth.entities.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JWTService {

    private static final String TOKEN_TYPE = "typ";
    private static final String ACCESS_TOKEN = "access";
    private static final String REFRESH_TOKEN = "refresh";

    private final SecretKey signingKey;

    private final JwtParser accessTokenParser;
    private final JwtParser refreshTokenParser;

    private final String issuer;
    private final String accessAudience;
    private final String refreshAudience;

    @Getter
    private final long accessTtlSeconds;

    @Getter
    private final long refreshTtlSeconds;

    public JWTService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.issuer}") String issuer,
            @Value("${security.jwt.access-audience}") String accessAudience,
            @Value("${security.jwt.refresh-audience}") String refreshAudience,
            @Value("${security.jwt.access-ttl-seconds}") long accessTtlSeconds,
            @Value("${security.jwt.refresh-ttl-seconds}") long refreshTtlSeconds) {

        if (accessTtlSeconds <= 0 || refreshTtlSeconds <= accessTtlSeconds) {
            throw new IllegalArgumentException("Invalid JWT expiration configuration");
        }

        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.issuer = issuer;
        this.accessAudience = accessAudience;
        this.refreshAudience = refreshAudience;
        this.accessTtlSeconds = accessTtlSeconds;
        this.refreshTtlSeconds = refreshTtlSeconds;

        this.accessTokenParser = buildParser(ACCESS_TOKEN, accessAudience);
        this.refreshTokenParser = buildParser(REFRESH_TOKEN, refreshAudience);
    }

    // Initialize reusable, thread-safe parsers once.

    private JwtParser buildParser(String tokenType, String audience) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .requireAudience(audience)
                .require(TOKEN_TYPE, tokenType)
                .build();
    }

    // Access token generation

    public String generateAccessToken(User user) {
        return generateToken(
                user.getEmail(),
                UUID.randomUUID().toString(),
                ACCESS_TOKEN,
                accessAudience,
                accessTtlSeconds
        );
    }

    // Refresh token generation

    public String generateRefreshToken(User user, String jti) {
        if (jti == null || jti.isBlank()) {
            throw new IllegalArgumentException("Refresh token JTI is required");
        }
        return generateToken(
                user.getEmail(),
                jti,
                REFRESH_TOKEN,
                refreshAudience,
                refreshTtlSeconds
        );
    }

    // Common token generation

    private String generateToken(String subject, String jti,
                                 String tokenType, String audience,
                                 long ttlSeconds) {

        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("JWT subject is required");
        }

        Instant now = Instant.now();

        return Jwts.builder()
                .id(jti)
                .subject(subject)
                .issuer(issuer)
                .audience().add(audience).and()
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ttlSeconds)))
                .claim(TOKEN_TYPE, tokenType)
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    // Validate and extract access-token claims

    public Claims parseAccessToken(String token) {
        return parseAndValidate(token, accessTokenParser);
    }

    // Validate and extract refresh-token claims

    public Claims parseRefreshToken(String token) {
        return parseAndValidate(token, refreshTokenParser);
    }

    private Claims parseAndValidate(String token, JwtParser parser) {
        if (token == null || token.isBlank()) {
            throw new JwtException("JWT is missing");
        }

        Claims claims = parser.parseSignedClaims(token).getPayload();

        if (claims.getSubject() == null || claims.getSubject().isBlank()) {
            throw new JwtException("JWT subject is missing");
        }

        if (claims.getExpiration() == null) {
            throw new JwtException("JWT expiration is missing");
        }

        if (claims.getId() == null || claims.getId().isBlank()) {
            throw new JwtException("JWT identifier is missing");
        }

        if (claims.getIssuedAt() == null) {
            throw new JwtException("JWT issued-at claim is missing");
        }

        return claims;
    }

    // Optional convenience methods

    public boolean isAccessToken(String token) {
        try {
            parseAccessToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public boolean isRefreshToken(String token) {
        try {
            parseRefreshToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }
}
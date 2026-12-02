package com.glms.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {
    private final JwtProperties properties;
    private SecretKey key;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    void initialize() {
        if (properties.secret() == null || properties.secret().isBlank()) {
            throw new IllegalStateException("JWT_SECRET must be configured with a Base64 secret containing at least 32 bytes.");
        }
        byte[] decoded = Decoders.BASE64.decode(properties.secret());
        if (decoded.length < 32) {
            throw new IllegalStateException("JWT_SECRET must decode to at least 32 bytes for HS256.");
        }
        if (properties.expirationMinutes() < 1) {
            throw new IllegalStateException("JWT_EXPIRATION_MINUTES must be greater than zero.");
        }
        key = Keys.hmacShaKeyFor(decoded);
    }

    public String issue(String username, List<String> roles, List<String> modules) {
        Instant now = Instant.now();
        return Jwts.builder()
            .issuer(properties.issuer())
            .subject(username)
            .claim("roles", roles)
            .claim("modules", modules)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(properties.expirationMinutes() * 60)))
            .signWith(key)
            .compact();
    }

    public Claims parse(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        if (!properties.issuer().equals(claims.getIssuer())) {
            throw new IllegalArgumentException("Invalid JWT issuer.");
        }
        return claims;
    }
}

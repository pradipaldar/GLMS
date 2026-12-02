package com.glms.dto.auth;

import java.time.Instant;
import java.util.List;

public record LoginResponse(
    String accessToken,
    String tokenType,
    long expiresInSeconds,
    Instant expiresAt,
    String username,
    List<String> roles,
    List<String> modules
) {}

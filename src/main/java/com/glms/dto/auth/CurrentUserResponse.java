package com.glms.dto.auth;

import java.util.List;

public record CurrentUserResponse(String username, List<String> roles, List<String> modules) {}

package com.glms.service.auth;

import com.glms.dto.auth.LoginRequest;
import com.glms.dto.auth.LoginResponse;
import com.glms.security.JwtProperties;
import com.glms.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    public AuthService(JdbcTemplate jdbc, PasswordEncoder passwordEncoder,
                       JwtService jwtService, JwtProperties jwtProperties) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    public LoginResponse login(LoginRequest request) {
        List<Map<String, Object>> users = jdbc.queryForList(
            "SELECT USER_ID, USERNAME, PASSWORD_HASH, STATUS, FAILED_LOGIN_ATTEMPTS, LOCKED_UNTIL " +
            "FROM GLMS_USER WHERE UPPER(USERNAME)=UPPER(?)", request.username().trim());

        if (users.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password.");
        }

        Map<String, Object> user = users.get(0);
        long userId = ((Number) user.get("USER_ID")).longValue();
        String username = String.valueOf(user.get("USERNAME"));
        String status = String.valueOf(user.get("STATUS"));
        Timestamp lockedUntil = (Timestamp) user.get("LOCKED_UNTIL");

        if (!"ACTIVE".equalsIgnoreCase(status)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User account is not active.");
        }
        if (lockedUntil != null && lockedUntil.toInstant().isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.LOCKED, "Account is temporarily locked. Try again later.");
        }

        String storedHash = String.valueOf(user.get("PASSWORD_HASH"));
        if (!passwordEncoder.matches(request.password(), storedHash)) {
            Integer failed = jdbc.queryForObject(
                "SELECT FAILED_LOGIN_ATTEMPTS FROM GLMS_USER WHERE USER_ID=?", Integer.class, userId);
            int next = (failed == null ? 0 : failed) + 1;
            if (next >= MAX_FAILED_ATTEMPTS) {
                jdbc.update("UPDATE GLMS_USER SET FAILED_LOGIN_ATTEMPTS=?, LOCKED_UNTIL=SYSTIMESTAMP + INTERVAL '15' MINUTE WHERE USER_ID=?", next, userId);
            } else {
                jdbc.update("UPDATE GLMS_USER SET FAILED_LOGIN_ATTEMPTS=? WHERE USER_ID=?", next, userId);
            }
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password.");
        }

        jdbc.update("UPDATE GLMS_USER SET FAILED_LOGIN_ATTEMPTS=0, LOCKED_UNTIL=NULL, LAST_LOGIN_AT=SYSTIMESTAMP WHERE USER_ID=?", userId);
        List<String> roles = jdbc.queryForList(
            "SELECT ROLE_CODE FROM GLMS_USER_ROLE WHERE USER_ID=? AND STATUS='ACTIVE' ORDER BY ROLE_CODE",
            String.class, userId);
        List<String> modules = jdbc.queryForList(
            "SELECT MODULE_CODE FROM GLMS_USER_MODULE WHERE USER_ID=? AND STATUS='ACTIVE' ORDER BY MODULE_CODE",
            String.class, userId);

        if (roles.isEmpty() || modules.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No active roles or module permissions are assigned to this user.");
        }

        String token = jwtService.issue(username, roles, modules);
        long expiresIn = jwtProperties.expirationMinutes() * 60;
        return new LoginResponse(token, "Bearer", expiresIn, Instant.now().plusSeconds(expiresIn),
                                 username, roles, modules);
    }
}

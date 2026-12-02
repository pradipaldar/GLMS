
package com.glms.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "/api/v1/auth/login".equals(request.getServletPath());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtService.parse(header.substring(7));

            String username = claims.getSubject();

            if (username == null || username.isBlank()) {
                throw new IllegalArgumentException("JWT subject is missing.");
            }

            List<String> roles = claims.get("roles", List.class);
            List<String> modules = claims.get("modules", List.class);

            List<SimpleGrantedAuthority> authorities = new ArrayList<>();

            if (roles != null) {
                roles.stream()
                        .filter(v -> v != null && !v.isBlank())
                        .map(v -> v.startsWith("ROLE_") ? v : "ROLE_" + v)
                        .map(SimpleGrantedAuthority::new)
                        .forEach(authorities::add);
            }

            if (modules != null) {
                modules.stream()
                        .filter(v -> v != null && !v.isBlank())
                        .map(v -> v.startsWith("MODULE_") ? v : "MODULE_" + v)
                        .map(SimpleGrantedAuthority::new)
                        .forEach(authorities::add);
            }

            var principal = User.withUsername(username)
                    .password("")
                    .authorities(authorities)
                    .build();

            var authentication = new UsernamePasswordAuthenticationToken(
                    principal, null, authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (Exception ex) {
            SecurityContextHolder.clearContext();
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired access token.");
            return;
        }

        chain.doFilter(request, response);
    }
}


package com.centring.master.security;

import io.jsonwebtoken.Claims;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    private static final Logger log =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "OPTIONS".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        log.info("JWT Filter executed for: {}", request.getRequestURI());

        log.info("Authorization header present: {}",
                authHeader != null && authHeader.startsWith("Bearer "));

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        boolean valid = jwtService.isTokenValid(token);

        log.info("JWT token valid: {}", valid);

        if (valid
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            log.info("Existing authentication: {}",
                    SecurityContextHolder.getContext().getAuthentication());

            Claims claims = jwtService.extractClaims(token);

            UUID userId = UUID.fromString(claims.getSubject());

            UUID organizationId = UUID.fromString(
                    claims.get("organizationId", String.class)
            );

            String role = claims.get("role", String.class);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userId,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + role))
                    );

            authentication.setDetails(organizationId);

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            log.info("JWT authentication successfully set: {}",
                    SecurityContextHolder.getContext()
                            .getAuthentication().isAuthenticated());
        }
        log.info("Authentication before continuing: {}",
                SecurityContextHolder.getContext()
                        .getAuthentication());

        filterChain.doFilter(request, response);
    }
}

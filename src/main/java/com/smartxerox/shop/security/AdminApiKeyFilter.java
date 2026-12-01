package com.smartxerox.shop.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class AdminApiKeyFilter extends OncePerRequestFilter {
    private static final String HEADER = "X-Shop-Admin-Key";
    private final String configuredKey;

    public AdminApiKeyFilter(String configuredKey) {
        this.configuredKey = configuredKey == null ? "" : configuredKey;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        String method = request.getMethod();
        boolean registration = "POST".equals(method) && "/api/v1/shops".equals(path);
        boolean statusChange = "PATCH".equals(method) && path.matches("/api/v1/shops/[^/]+/status");
        return !(registration || statusChange);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                   FilterChain filterChain) throws ServletException, IOException {
        if (configuredKey.isBlank()) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.setContentType("application/json");
            response.getWriter().write("{\"status\":503,\"error\":\"Service Unavailable\",\"message\":\"Admin API key is not configured.\"}");
            return;
        }

        String suppliedKey = request.getHeader(HEADER);
        boolean valid = suppliedKey != null && MessageDigest.isEqual(
                configuredKey.getBytes(StandardCharsets.UTF_8),
                suppliedKey.getBytes(StandardCharsets.UTF_8));
        if (!valid) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Valid admin API key required.\"}");
            return;
        }
        filterChain.doFilter(request, response);
    }
}

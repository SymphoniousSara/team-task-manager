package com.symphony.task_service.security;

import com.symphony.task_service.security.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        log.info("=== JWT Filter Debug ===");
        log.info("Request: {} {}", request.getMethod(), request.getRequestURI());

        String jwt = null;

        // Try to get token from Authorization header first
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            log.info("✅ JWT found in Authorization header");
        }

        // If not in header, try to get from cookie
        if (jwt == null && request.getCookies() != null) {
            log.info("Checking cookies...");
            for (Cookie cookie : request.getCookies()) {
                log.info("Cookie: {} = {}", cookie.getName(),
                        cookie.getValue().substring(0, Math.min(20, cookie.getValue().length())) + "...");

                if ("jwt_token".equals(cookie.getName())) {
                    jwt = cookie.getValue();
                    log.info("✅ JWT found in cookie");
                    break;
                }
            }
        }

        if (jwt == null) {
            log.warn("❌ No JWT token found in request");
            filterChain.doFilter(request, response);
            return;
        }

        // If we have a JWT token, validate and authenticate
        try {
            log.info("Validating JWT...");
            if (jwtUtil.validateToken(jwt)) {
                Long userId = jwtUtil.extractUserId(jwt);
                String email = jwtUtil.extractUserEmail(jwt);

                log.info("✅ JWT valid! userId={}, email={}", userId, email);

                // Create authentication token
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userId,  // Principal is userId
                                null,
                                Collections.emptyList()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authToken);
                request.setAttribute("X-User-Id", userId);
                log.info("✅ Authentication set in SecurityContext");
            } else {
                log.warn("❌ JWT validation failed");
            }
        } catch (Exception e) {
            log.error("❌ JWT authentication error: {}", e.getMessage(), e);
        }

        // Continue filter chain
        filterChain.doFilter(request, response);
    }
}
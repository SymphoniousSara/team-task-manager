package com.symphony.user_service.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    /**
     * Logout endpoint
     * With JWT, logout is handled client-side (delete token)
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        log.info("User logged out");
//        Map<String, String> response = new HashMap<>();
//        response.put("message", "Logged out successfully");

        Cookie jwtCookie = new Cookie("jwt_token", null);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(false);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(0);
        jwtCookie.setDomain("localhost");
        response.addCookie(jwtCookie);

        Cookie sessionCookie = new Cookie("JSESSIONID", null);
        sessionCookie.setPath("/");
        sessionCookie.setMaxAge(0);
        response.addCookie(sessionCookie);

        return ResponseEntity.ok().build();
    }

    /**
     * OAuth2 failure handler
     */
    @GetMapping("/oauth2/failure")
    public ResponseEntity<Map<String, String>> oauth2Failure() {
        log.error("OAuth2 authentication failed");
        Map<String, String> response = new HashMap<>();
        response.put("error", "Authentication failed");
        return ResponseEntity.status(401).body(response);
    }
}
package com.flightbooking.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * This controller handles authentication-related requests,
 * like checking if a user is logged in.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /**
     * An endpoint to check the current user's authentication status.
     * The frontend will call this on page load.
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        // Get the authentication object from Spring Security's context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Check if the user is authenticated (and not the "anonymousUser")
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getPrincipal())) {
            // Return the username
            return ResponseEntity.ok(Map.of("username", authentication.getName()));
        }

        // If not authenticated, return an unauthorized error
        return ResponseEntity.status(401).body(Map.of("error", "User not authenticated"));
    }
}
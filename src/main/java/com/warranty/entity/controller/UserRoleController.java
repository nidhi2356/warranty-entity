package com.warranty.entity.controller;

import com.warranty.entity.model.User;
import com.warranty.entity.service.UserRoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user-role")
@CrossOrigin(origins = {
        "http://localhost:3000",
        "http://localhost:3001",
        "http://localhost:3002",
        "http://localhost:3003"
})
public class UserRoleController {

    private final UserRoleService userRoleService;

    public UserRoleController(UserRoleService userRoleService) {
        this.userRoleService = userRoleService;
    }

    /**
     * Get current user's role information and feature access
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getUserRoleInfo(Authentication authentication) {
        try {
            String userEmail = getUserIdFromAuthentication(authentication);
            Map<String, Object> roleInfo = userRoleService.getUserRoleInfo(userEmail);
            return ResponseEntity.ok(roleInfo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Check if current user can create more warranty entries
     */
    @GetMapping("/entry-limit")
    public ResponseEntity<Map<String, Object>> checkEntryLimit(Authentication authentication) {
        try {
            String userEmail = getUserIdFromAuthentication(authentication);
            Map<String, Object> limitInfo = userRoleService.checkEntryLimit(userEmail);
            return ResponseEntity.ok(limitInfo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Upgrade current user to premium role
     */
    @PostMapping("/upgrade-to-premium")
    public ResponseEntity<Map<String, Object>> upgradeToPremium(Authentication authentication) {
        try {
            String userEmail = getUserIdFromAuthentication(authentication);
            User updatedUser = userRoleService.upgradeToPremium(userEmail);
            
            Map<String, Object> response = Map.of(
                "message", "Successfully upgraded to premium user",
                "email", updatedUser.getEmail(),
                "role", updatedUser.getUserRole().getRoleName(),
                "isPremium", updatedUser.isPremiumUser(),
                "maxEntries", updatedUser.getMaxEntries(),
                "hasOcrAccess", updatedUser.hasOcrAccess()
            );
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Downgrade current user to normal role
     */
    @PostMapping("/downgrade-to-normal")
    public ResponseEntity<Map<String, Object>> downgradeToNormal(Authentication authentication) {
        try {
            String userEmail = getUserIdFromAuthentication(authentication);
            User updatedUser = userRoleService.downgradeToNormal(userEmail);
            
            Map<String, Object> response = Map.of(
                "message", "Successfully downgraded to normal user",
                "email", updatedUser.getEmail(),
                "role", updatedUser.getUserRole().getRoleName(),
                "isPremium", updatedUser.isPremiumUser(),
                "maxEntries", updatedUser.getMaxEntries(),
                "hasOcrAccess", updatedUser.hasOcrAccess()
            );
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Check if current user has access to a specific feature
     */
    @GetMapping("/feature-access/{feature}")
    public ResponseEntity<Map<String, Object>> checkFeatureAccess(@PathVariable String feature,
                                                                 Authentication authentication) {
        try {
            String userEmail = getUserIdFromAuthentication(authentication);
            boolean hasAccess = userRoleService.hasFeatureAccess(userEmail, feature);
            
            Map<String, Object> response = Map.of(
                "feature", feature,
                "hasAccess", hasAccess,
                "userEmail", userEmail
            );
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private String getUserIdFromAuthentication(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            return userDetails.getUsername();
        }
        throw new RuntimeException("User not authenticated");
    }
}

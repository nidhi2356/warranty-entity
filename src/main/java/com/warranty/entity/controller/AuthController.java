package com.warranty.entity.controller;

import com.warranty.entity.dto.AuthRequest;
import com.warranty.entity.dto.LoginResponse;
import com.warranty.entity.dto.UserRegistrationRequest;
import com.warranty.entity.model.User;
import com.warranty.entity.service.AuthService;
import com.warranty.entity.service.UserRoleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {
        "http://localhost:3000",
        "http://localhost:3001",
        "http://localhost:3002",
        "http://localhost:3003"
})
public class AuthController {

    private final AuthService authService;
    private final UserRoleService userRoleService;

    public AuthController(AuthService authService, UserRoleService userRoleService) {
        this.authService = authService;
        this.userRoleService = userRoleService;
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponse> registerUser(@Valid @RequestBody UserRegistrationRequest request) {
        try {
            LoginResponse response = authService.registerUser(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody AuthRequest request) {
        try {
            LoginResponse response = authService.authenticateUser(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/google")
    public ResponseEntity<LoginResponse> googleAuth(@RequestBody Map<String, String> request) {
        try {
            String googleId = request.get("googleId");
            String email = request.get("email");
            String firstName = request.get("firstName");
            String lastName = request.get("lastName");

            if (googleId == null || email == null || firstName == null || lastName == null) {
                return ResponseEntity.badRequest().build();
            }

            LoginResponse response = authService.authenticateWithGoogle(googleId, email, firstName, lastName);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get current user profile information including role details
     * This endpoint can be called after login to get user's current role and features
     */
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getUserProfile(Authentication authentication) {
        try {
            String userEmail = getUserIdFromAuthentication(authentication);
            Map<String, Object> profileInfo = userRoleService.getUserRoleInfo(userEmail);
            
            // Add additional profile information
            profileInfo.put("message", "Profile retrieved successfully");
            profileInfo.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(profileInfo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Validate current user's authentication and return role information
     * This endpoint can be used to check if user is still authenticated and get their role
     */
    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateAuthentication(Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("error", "User not authenticated"));
            }

            String userEmail = getUserIdFromAuthentication(authentication);
            Map<String, Object> roleInfo = userRoleService.getUserRoleInfo(userEmail);
            
            Map<String, Object> response = new HashMap<>();
            response.put("authenticated", true);
            response.put("message", "Authentication valid");
            response.put("user", roleInfo);
            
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

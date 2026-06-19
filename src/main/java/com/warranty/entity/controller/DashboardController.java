package com.warranty.entity.controller;

import com.warranty.entity.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = {
        "http://localhost:3000",
        "http://localhost:3001",
        "http://localhost:3002",
        "http://localhost:3003"
})
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDashboardData(Authentication authentication) {
        try {
            String userId = getUserIdFromAuthentication(authentication);
            Map<String, Object> dashboardData = dashboardService.getDashboardData(userId);
            return ResponseEntity.ok(dashboardData);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/warranties/summary")
    public ResponseEntity<Map<String, Object>> getWarrantySummary(Authentication authentication) {
        try {
            String userId = getUserIdFromAuthentication(authentication);
            Map<String, Object> summary = dashboardService.getWarrantySummary(userId);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/bills/summary")
    public ResponseEntity<Map<String, Object>> getBillSummary(Authentication authentication) {
        try {
            String userId = getUserIdFromAuthentication(authentication);
            Map<String, Object> summary = dashboardService.getBillSummary(userId);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }

    }

    private String getUserIdFromAuthentication(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            // In a real implementation, you might want to get the actual user ID from the database
            // For now, we'll use the email as a placeholder
            return userDetails.getUsername();
        }
        throw new RuntimeException("User not authenticated");
    }
}

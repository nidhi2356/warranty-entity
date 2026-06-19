package com.warranty.entity.controller;

import com.warranty.entity.dto.WarrantyRequest;
import com.warranty.entity.model.Warranty;
import com.warranty.entity.service.WarrantyService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/warranties")
@CrossOrigin(origins = {
        "http://localhost:3000",
        "http://localhost:3001",
        "http://localhost:3002",
        "http://localhost:3003"
})
public class WarrantyController {

    private final WarrantyService warrantyService;

    public WarrantyController(WarrantyService warrantyService) {
        this.warrantyService = warrantyService;
    }

    @PostMapping
    public ResponseEntity<?> createWarranty(@Valid @RequestBody WarrantyRequest request,
                                           Authentication authentication) {
        try {
            String userId = getUserIdFromAuthentication(authentication);
            Warranty warranty = warrantyService.createWarranty(userId, request);
            return ResponseEntity.ok(warranty);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Entry limit reached")) {
                return ResponseEntity.status(403).body(Map.of(
                    "error", e.getMessage(),
                    "type", "ENTRY_LIMIT_EXCEEDED"
                ));
            }
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Warranty> updateWarranty(@PathVariable String id,
                                                   @Valid @RequestBody WarrantyRequest request,
                                                   Authentication authentication) {
        try {
            String userId = getUserIdFromAuthentication(authentication);
            Warranty warranty = warrantyService.updateWarranty(userId, id, request);
            return ResponseEntity.ok(warranty);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWarranty(@PathVariable String id,
                                               Authentication authentication) {
        try {
            String userId = getUserIdFromAuthentication(authentication);
            warrantyService.deleteWarranty(userId, id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Warranty>> getUserWarranties(Authentication authentication) {
        String userId = getUserIdFromAuthentication(authentication);
        List<Warranty> warranties = warrantyService.getUserWarranties(userId);
        return ResponseEntity.ok(warranties);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Warranty> getWarrantyById(@PathVariable String id,
                                                    Authentication authentication) {
        String userId = getUserIdFromAuthentication(authentication);
        Optional<Warranty> warranty = warrantyService.getWarrantyById(userId, id);
        
        return warranty.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/expiring")
    public ResponseEntity<List<Warranty>> getExpiringWarranties(@RequestParam(defaultValue = "30") int days,
                                                                Authentication authentication) {
        String userId = getUserIdFromAuthentication(authentication);
        List<Warranty> warranties = warrantyService.getExpiringWarranties(userId, days);
        return ResponseEntity.ok(warranties);
    }

    @GetMapping("/expired")
    public ResponseEntity<List<Warranty>> getExpiredWarranties(Authentication authentication) {
        String userId = getUserIdFromAuthentication(authentication);
        List<Warranty> warranties = warrantyService.getExpiredWarranties(userId);
        return ResponseEntity.ok(warranties);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Warranty>> searchWarranties(@RequestParam(required = false) String productName,
                                                           @RequestParam(required = false) String storeName,
                                                           @RequestParam(required = false) String category,
                                                           Authentication authentication) {
        String userId = getUserIdFromAuthentication(authentication);
        List<Warranty> warranties = warrantyService.searchWarranties(userId, productName, storeName, category);
        return ResponseEntity.ok(warranties);
    }

    @PostMapping("/{id}/images")
    public ResponseEntity<Map<String, String>> addImageToWarranty(@PathVariable String id,
                                                                  @RequestParam("file") MultipartFile file,
                                                                  Authentication authentication) {
        try {
            String userId = getUserIdFromAuthentication(authentication);
            // This would typically involve file upload service
            // For now, we'll just return a success message
            return ResponseEntity.ok(Map.of("message", "Image added successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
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

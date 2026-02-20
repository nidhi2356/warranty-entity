package com.warranty.entity.service;

import com.warranty.entity.model.User;
import com.warranty.entity.model.UserRole;
import com.warranty.entity.repository.UserRepository;
import com.warranty.entity.repository.WarrantyRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class UserRoleService {

    private final UserRepository userRepository;
    private final WarrantyRepository warrantyRepository;

    public UserRoleService(UserRepository userRepository, WarrantyRepository warrantyRepository) {
        this.userRepository = userRepository;
        this.warrantyRepository = warrantyRepository;
    }

    /**
     * Upgrade user to premium role
     * 
     * @param userEmail The email of the user to upgrade
     * @return Updated user information
     */
    public User upgradeToPremium(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (user.isPremiumUser()) {
            throw new RuntimeException("User is already a premium user");
        }
        
        user.setUserRole(UserRole.PREMIUM_USER);
        return userRepository.save(user);
    }

    /**
     * Downgrade user to normal role
     * 
     * @param userEmail The email of the user to downgrade
     * @return Updated user information
     */
    public User downgradeToNormal(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (user.isNormalUser()) {
            throw new RuntimeException("User is already a normal user");
        }
        
        user.setUserRole(UserRole.NORMAL_USER);
        return userRepository.save(user);
    }

    /**
     * Get user's current role and feature access
     * 
     * @param userEmail The email of the user
     * @return Map containing role information and feature access
     */
    public Map<String, Object> getUserRoleInfo(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Map<String, Object> roleInfo = new HashMap<>();
        roleInfo.put("email", user.getEmail());
        roleInfo.put("firstName", user.getFirstName());
        roleInfo.put("lastName", user.getLastName());
        roleInfo.put("role", user.getUserRole().getRoleName());
        roleInfo.put("isPremium", user.isPremiumUser());
        roleInfo.put("maxEntries", user.getMaxEntries());
        roleInfo.put("hasOcrAccess", user.hasOcrAccess());
        roleInfo.put("currentEntries", getCurrentEntryCount(userEmail));
        
        return roleInfo;
    }

    /**
     * Check if user can create more warranty entries
     * 
     * @param userEmail The email of the user
     * @return Map containing whether user can create entries and remaining count
     */
    public Map<String, Object> checkEntryLimit(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        long currentEntries = getCurrentEntryCount(userEmail);
        int maxEntries = user.getMaxEntries();
        boolean canCreate = currentEntries < maxEntries;
        long remainingEntries = Math.max(0, maxEntries - currentEntries);
        
        Map<String, Object> limitInfo = new HashMap<>();
        limitInfo.put("canCreate", canCreate);
        limitInfo.put("currentEntries", currentEntries);
        limitInfo.put("maxEntries", maxEntries);
        limitInfo.put("remainingEntries", remainingEntries);
        limitInfo.put("isPremium", user.isPremiumUser());
        
        return limitInfo;
    }

    /**
     * Get current warranty entry count for user
     * 
     * @param userEmail The email of the user
     * @return Current number of active warranty entries
     */
    private long getCurrentEntryCount(String userEmail) {
        return warrantyRepository.countByUserIdAndActiveTrue(userEmail);
    }

    /**
     * Validate if user has access to a specific feature
     * 
     * @param userEmail The email of the user
     * @param feature The feature to check access for
     * @return Whether user has access to the feature
     */
    public boolean hasFeatureAccess(String userEmail, String feature) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return switch (feature.toLowerCase()) {
            case "ocr" -> user.hasOcrAccess();
            case "unlimited_entries" -> user.isPremiumUser();
            default -> false;
        };
    }
}

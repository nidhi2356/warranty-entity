package com.warranty.entity.service;

import com.warranty.entity.dto.WarrantyRequest;
import com.warranty.entity.model.User;
import com.warranty.entity.model.Warranty;
import com.warranty.entity.repository.UserRepository;
import com.warranty.entity.repository.WarrantyRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class WarrantyService {

    private final WarrantyRepository warrantyRepository;
    private final UserRepository userRepository;

    public WarrantyService(WarrantyRepository warrantyRepository, UserRepository userRepository) {
        this.warrantyRepository = warrantyRepository;
        this.userRepository = userRepository;
    }

    public Warranty createWarranty(String userId, WarrantyRequest request) {
        // Check if user exists and get their role
        User user = userRepository.findByEmail(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Check entry limit for normal users
        if (user.isNormalUser()) {
            long currentEntries = warrantyRepository.countByUserIdAndActiveTrue(userId);
            if (currentEntries >= user.getMaxEntries()) {
                throw new RuntimeException("Entry limit reached. Normal users can only have " + user.getMaxEntries() + " entries. Upgrade to premium for unlimited entries.");
            }
        }

        Warranty warranty = new Warranty(userId, request.getProductName(), request.getStoreName(),
                request.getPurchaseDate(), request.getExpiryDate());
        
        warranty.setDescription(request.getDescription());
        warranty.setCategory(request.getCategory());
        warranty.setPurchasePrice(request.getPurchasePrice());
        warranty.setSerialNumber(request.getSerialNumber());
        warranty.setNotes(request.getNotes());
        warranty.setCreatedAt(LocalDateTime.now());
        warranty.setUpdatedAt(LocalDateTime.now());

        return warrantyRepository.save(warranty);
    }

    public Warranty updateWarranty(String userId, String warrantyId, WarrantyRequest request) {
        Optional<Warranty> existingWarranty = warrantyRepository.findById(warrantyId);
        
        if (existingWarranty.isEmpty() || !existingWarranty.get().getUserId().equals(userId)) {
            throw new RuntimeException("Warranty not found or access denied");
        }

        Warranty warranty = existingWarranty.get();
        warranty.setProductName(request.getProductName());
        warranty.setStoreName(request.getStoreName());
        warranty.setPurchaseDate(request.getPurchaseDate());
        warranty.setExpiryDate(request.getExpiryDate());
        warranty.setDescription(request.getDescription());
        warranty.setCategory(request.getCategory());
        warranty.setPurchasePrice(request.getPurchasePrice());
        warranty.setSerialNumber(request.getSerialNumber());
        warranty.setNotes(request.getNotes());
        warranty.setUpdatedAt(LocalDateTime.now());

        return warrantyRepository.save(warranty);
    }

    public void deleteWarranty(String userId, String warrantyId) {
        Optional<Warranty> warranty = warrantyRepository.findById(warrantyId);
        
        if (warranty.isEmpty() || !warranty.get().getUserId().equals(userId)) {
            throw new RuntimeException("Warranty not found or access denied");
        }

        Warranty warrantyToDelete = warranty.get();
        warrantyToDelete.setActive(false);
        warrantyToDelete.setUpdatedAt(LocalDateTime.now());
        warrantyRepository.save(warrantyToDelete);
    }

    public List<Warranty> getUserWarranties(String userId) {
        return warrantyRepository.findByUserIdAndActiveTrueOrderByExpiryDateAsc(userId);
    }

    public Optional<Warranty> getWarrantyById(String userId, String warrantyId) {
        Optional<Warranty> warranty = warrantyRepository.findById(warrantyId);
        
        if (warranty.isEmpty() || !warranty.get().getUserId().equals(userId)) {
            return Optional.empty();
        }
        
        return warranty;
    }

    public List<Warranty> getExpiringWarranties(String userId, int daysThreshold) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(daysThreshold);
        return warrantyRepository.findExpiringWarranties(userId, startDate, endDate);
    }

    public List<Warranty> getExpiredWarranties(String userId) {
        return warrantyRepository.findExpiredWarranties(userId, LocalDate.now());
    }

    public List<Warranty> searchWarranties(String userId, String productName, String storeName, String category) {
        if (productName != null && !productName.trim().isEmpty()) {
            return warrantyRepository.findByUserIdAndProductNameContainingIgnoreCaseAndActiveTrue(userId, productName);
        } else if (storeName != null && !storeName.trim().isEmpty()) {
            return warrantyRepository.findByUserIdAndStoreNameContainingIgnoreCaseAndActiveTrue(userId, storeName);
        } else if (category != null && !category.trim().isEmpty()) {
            return warrantyRepository.findByUserIdAndCategoryAndActiveTrue(userId, category);
        }
        
        return getUserWarranties(userId);
    }

    public void addImageToWarranty(String userId, String warrantyId, String imageUrl) {
        Optional<Warranty> warranty = warrantyRepository.findById(warrantyId);
        
        if (warranty.isEmpty() || !warranty.get().getUserId().equals(userId)) {
            throw new RuntimeException("Warranty not found or access denied");
        }

        Warranty warrantyToUpdate = warranty.get();
        if (warrantyToUpdate.getImageUrls() == null) {
            warrantyToUpdate.setImageUrls(List.of(imageUrl));
        } else {
            warrantyToUpdate.getImageUrls().add(imageUrl);
        }
        
        warrantyToUpdate.setUpdatedAt(LocalDateTime.now());
        warrantyRepository.save(warrantyToUpdate);
    }
}

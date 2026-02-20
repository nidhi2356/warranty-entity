package com.warranty.entity.repository;

import com.warranty.entity.model.Warranty;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WarrantyRepository extends MongoRepository<Warranty, String> {
    
    List<Warranty> findByUserIdAndActiveTrue(String userId);
    
    List<Warranty> findByUserIdAndActiveTrueOrderByExpiryDateAsc(String userId);
    
    @Query("{'userId': ?0, 'active': true, 'expiryDate': {$gte: ?1, $lte: ?2}}")
    List<Warranty> findExpiringWarranties(String userId, LocalDate startDate, LocalDate endDate);
    
    @Query("{'userId': ?0, 'active': true, 'expiryDate': {$lt: ?1}}")
    List<Warranty> findExpiredWarranties(String userId, LocalDate currentDate);
    
    List<Warranty> findByUserIdAndProductNameContainingIgnoreCaseAndActiveTrue(String userId, String productName);
    
    List<Warranty> findByUserIdAndStoreNameContainingIgnoreCaseAndActiveTrue(String userId, String storeName);
    
    List<Warranty> findByUserIdAndCategoryAndActiveTrue(String userId, String category);
    
    long countByUserIdAndActiveTrue(String userId);
}

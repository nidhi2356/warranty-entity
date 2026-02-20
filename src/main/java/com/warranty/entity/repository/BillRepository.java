package com.warranty.entity.repository;

import com.warranty.entity.model.Bill;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BillRepository extends MongoRepository<Bill, String> {
    
    List<Bill> findByUserIdAndActiveTrue(String userId);
    
    List<Bill> findByUserIdAndActiveTrueOrderByDueDateAsc(String userId);
    
    @Query("{'userId': ?0, 'active': true, 'dueDate': {$gte: ?1, $lte: ?2}}")
    List<Bill> findDueBills(String userId, LocalDate startDate, LocalDate endDate);
    
    @Query("{'userId': ?0, 'active': true, 'dueDate': {$lt: ?1}, 'paymentStatus': 'PENDING'}")
    List<Bill> findOverdueBills(String userId, LocalDate currentDate);
    
    List<Bill> findByUserIdAndPaymentStatusAndActiveTrue(String userId, String paymentStatus);
    
    List<Bill> findByUserIdAndStoreNameContainingIgnoreCaseAndActiveTrue(String userId, String storeName);
    
    List<Bill> findByUserIdAndCategoryAndActiveTrue(String userId, String category);
    
    List<Bill> findByUserIdAndBillNumberContainingIgnoreCaseAndActiveTrue(String userId, String billNumber);
}

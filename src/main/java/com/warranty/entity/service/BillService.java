package com.warranty.entity.service;

import com.warranty.entity.dto.BillRequest;
import com.warranty.entity.model.Bill;
import com.warranty.entity.repository.BillRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BillService {

    private final BillRepository billRepository;

    public BillService(BillRepository billRepository) {
        this.billRepository = billRepository;
    }

    public Bill createBill(String userId, BillRequest request) {
        Bill bill = new Bill(userId, request.getBillNumber(), request.getStoreName(),
                request.getCategory(), request.getBillDate(), 
                request.getAmount() != null ? request.getAmount().doubleValue() : 0.0);
        
        bill.setDueDate(request.getDueDate());
        bill.setCurrency(request.getCurrency());
        bill.setDescription(request.getDescription());
        bill.setNotes(request.getNotes());
        bill.setCreatedAt(LocalDateTime.now());
        bill.setUpdatedAt(LocalDateTime.now());

        return billRepository.save(bill);
    }

    public Bill updateBill(String userId, String billId, BillRequest request) {
        Optional<Bill> existingBill = billRepository.findById(billId);
        
        if (existingBill.isEmpty() || !existingBill.get().getUserId().equals(userId)) {
            throw new RuntimeException("Bill not found or access denied");
        }

        Bill bill = existingBill.get();
        bill.setBillNumber(request.getBillNumber());
        bill.setStoreName(request.getStoreName());
        bill.setCategory(request.getCategory());
        bill.setBillDate(request.getBillDate());
        bill.setDueDate(request.getDueDate());
        bill.setAmount(request.getAmount());
        bill.setCurrency(request.getCurrency());
        bill.setDescription(request.getDescription());
        bill.setNotes(request.getNotes());
        bill.setUpdatedAt(LocalDateTime.now());

        return billRepository.save(bill);
    }

    public void deleteBill(String userId, String billId) {
        Optional<Bill> bill = billRepository.findById(billId);
        
        if (bill.isEmpty() || !bill.get().getUserId().equals(userId)) {
            throw new RuntimeException("Bill not found or access denied");
        }

        Bill billToDelete = bill.get();
        billToDelete.setActive(false);
        billToDelete.setUpdatedAt(LocalDateTime.now());
        billRepository.save(billToDelete);
    }

    public List<Bill> getUserBills(String userId) {
        return billRepository.findByUserIdAndActiveTrueOrderByDueDateAsc(userId);
    }

    public Optional<Bill> getBillById(String userId, String billId) {
        Optional<Bill> bill = billRepository.findById(billId);
        
        if (bill.isEmpty() || !bill.get().getUserId().equals(userId)) {
            return Optional.empty();
        }
        
        return bill;
    }

    public List<Bill> getDueBills(String userId, int daysThreshold) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(daysThreshold);
        return billRepository.findDueBills(userId, startDate, endDate);
    }

    public List<Bill> getOverdueBills(String userId) {
        return billRepository.findOverdueBills(userId, LocalDate.now());
    }

    public List<Bill> getBillsByStatus(String userId, String paymentStatus) {
        return billRepository.findByUserIdAndPaymentStatusAndActiveTrue(userId, paymentStatus);
    }

    public List<Bill> searchBills(String userId, String billNumber, String storeName, String category) {
        if (billNumber != null && !billNumber.trim().isEmpty()) {
            return billRepository.findByUserIdAndBillNumberContainingIgnoreCaseAndActiveTrue(userId, billNumber);
        } else if (storeName != null && !storeName.trim().isEmpty()) {
            return billRepository.findByUserIdAndStoreNameContainingIgnoreCaseAndActiveTrue(userId, storeName);
        } else if (category != null && !category.trim().isEmpty()) {
            return billRepository.findByUserIdAndCategoryAndActiveTrue(userId, category);
        }
        
        return getUserBills(userId);
    }

    public void markBillAsPaid(String userId, String billId) {
        Optional<Bill> bill = billRepository.findById(billId);
        
        if (bill.isEmpty() || !bill.get().getUserId().equals(userId)) {
            throw new RuntimeException("Bill not found or access denied");
        }

        Bill billToUpdate = bill.get();
        billToUpdate.markAsPaid();
        billRepository.save(billToUpdate);
    }

    public void addImageToBill(String userId, String billId, String imageUrl) {
        Optional<Bill> bill = billRepository.findById(billId);
        
        if (bill.isEmpty() || !bill.get().getUserId().equals(userId)) {
            throw new RuntimeException("Bill not found or access denied");
        }

        Bill billToUpdate = bill.get();
        if (billToUpdate.getImageUrls() == null) {
            billToUpdate.setImageUrls(List.of(imageUrl));
        } else {
            billToUpdate.getImageUrls().add(imageUrl);
        }
        
        billToUpdate.setUpdatedAt(LocalDateTime.now());
        billRepository.save(billToUpdate);
    }
}

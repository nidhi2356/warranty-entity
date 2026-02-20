package com.warranty.entity.service;

import com.warranty.entity.model.Bill;
import com.warranty.entity.model.Warranty;
import com.warranty.entity.repository.BillRepository;
import com.warranty.entity.repository.WarrantyRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final WarrantyRepository warrantyRepository;
    private final BillRepository billRepository;

    public DashboardService(WarrantyRepository warrantyRepository, BillRepository billRepository) {
        this.warrantyRepository = warrantyRepository;
        this.billRepository = billRepository;
    }

    public Map<String, Object> getDashboardData(String userId) {
        Map<String, Object> dashboardData = new HashMap<>();
        
        // Get warranties
        List<Warranty> activeWarranties = warrantyRepository.findByUserIdAndActiveTrueOrderByExpiryDateAsc(userId);
        List<Warranty> expiringWarranties = warrantyRepository.findExpiringWarranties(userId, LocalDate.now(), LocalDate.now().plusDays(30));
        List<Warranty> expiredWarranties = warrantyRepository.findExpiredWarranties(userId, LocalDate.now());
        
        // Get bills
        List<Bill> activeBills = billRepository.findByUserIdAndActiveTrueOrderByDueDateAsc(userId);
        List<Bill> dueBills = billRepository.findDueBills(userId, LocalDate.now(), LocalDate.now().plusDays(7));
        List<Bill> overdueBills = billRepository.findOverdueBills(userId, LocalDate.now());
        
        // Calculate statistics
        long totalWarranties = activeWarranties.size();
        long expiringSoon = expiringWarranties.size();
        long expired = expiredWarranties.size();
        
        long totalBills = activeBills.size();
        long dueSoon = dueBills.size();
        long overdue = overdueBills.size();
        
        double totalBillAmount = activeBills.stream()
                .filter(bill -> "PENDING".equals(bill.getPaymentStatus()))
                .mapToDouble(Bill::getAmount)
                .sum();
        
        // Add data to dashboard
        dashboardData.put("warranties", Map.of(
            "total", totalWarranties,
            "expiringSoon", expiringSoon,
            "expired", expired,
            "active", activeWarranties,
            "expiring", expiringWarranties,
            "expiredList", expiredWarranties
        ));
        
        dashboardData.put("bills", Map.of(
            "total", totalBills,
            "dueSoon", dueSoon,
            "overdue", overdue,
            "totalAmount", totalBillAmount,
            "active", activeBills,
            "due", dueBills,
            "overdueList", overdueBills
        ));
        
        // Add summary
        dashboardData.put("summary", Map.of(
            "totalItems", totalWarranties + totalBills,
            "urgentItems", expiringSoon + dueSoon + overdue,
            "totalOutstandingAmount", totalBillAmount
        ));
        
        return dashboardData;
    }

    public Map<String, Object> getWarrantySummary(String userId) {
        List<Warranty> warranties = warrantyRepository.findByUserIdAndActiveTrueOrderByExpiryDateAsc(userId);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("total", warranties.size());
        summary.put("expiringSoon", warranties.stream()
                .filter(w -> w.isExpiringSoon(30))
                .count());
        summary.put("expired", warranties.stream()
                .filter(Warranty::isExpired)
                .count());
        
        return summary;
    }

    public Map<String, Object> getBillSummary(String userId) {
        List<Bill> bills = billRepository.findByUserIdAndActiveTrueOrderByDueDateAsc(userId);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("total", bills.size());
        summary.put("pending", bills.stream()
                .filter(b -> "PENDING".equals(b.getPaymentStatus()))
                .count());
        summary.put("paid", bills.stream()
                .filter(b -> "PAID".equals(b.getPaymentStatus()))
                .count());
        summary.put("overdue", bills.stream()
                .filter(Bill::isOverdue)
                .count());
        
        double totalPending = bills.stream()
                .filter(b -> "PENDING".equals(b.getPaymentStatus()))
                .mapToDouble(Bill::getAmount)
                .sum();
        
        summary.put("totalPendingAmount", totalPending);
        
        return summary;
    }
}

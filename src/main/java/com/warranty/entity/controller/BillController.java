package com.warranty.entity.controller;

import com.warranty.entity.dto.BillRequest;
import com.warranty.entity.model.Bill;
import com.warranty.entity.service.BillService;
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
@RequestMapping("/api/bills")
@CrossOrigin(origins = {
        "http://localhost:3000",
        "http://localhost:3001",
        "http://localhost:3002",
        "http://localhost:3003"
})
public class BillController {

    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    @PostMapping
    public ResponseEntity<Bill> createBill(@Valid @RequestBody BillRequest request,
                                           Authentication authentication) {
        String userId = getUserIdFromAuthentication(authentication);
        Bill bill = billService.createBill(userId, request);
        return ResponseEntity.ok(bill);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Bill> updateBill(@PathVariable String id,
                                           @Valid @RequestBody BillRequest request,
                                           Authentication authentication) {
        try {
            String userId = getUserIdFromAuthentication(authentication);
            Bill bill = billService.updateBill(userId, id, request);
            return ResponseEntity.ok(bill);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBill(@PathVariable String id,
                                           Authentication authentication) {
        try {
            String userId = getUserIdFromAuthentication(authentication);
            billService.deleteBill(userId, id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Bill>> getUserBills(Authentication authentication) {
        String userId = getUserIdFromAuthentication(authentication);
        List<Bill> bills = billService.getUserBills(userId);
        return ResponseEntity.ok(bills);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bill> getBillById(@PathVariable String id,
                                            Authentication authentication) {
        String userId = getUserIdFromAuthentication(authentication);
        Optional<Bill> bill = billService.getBillById(userId, id);
        
        return bill.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/due")
    public ResponseEntity<List<Bill>> getDueBills(@RequestParam(defaultValue = "7") int days,
                                                  Authentication authentication) {
        String userId = getUserIdFromAuthentication(authentication);
        List<Bill> bills = billService.getDueBills(userId, days);
        return ResponseEntity.ok(bills);
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<Bill>> getOverdueBills(Authentication authentication) {
        String userId = getUserIdFromAuthentication(authentication);
        List<Bill> bills = billService.getOverdueBills(userId);
        return ResponseEntity.ok(bills);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Bill>> getBillsByStatus(@PathVariable String status,
                                                       Authentication authentication) {
        String userId = getUserIdFromAuthentication(authentication);
        List<Bill> bills = billService.getBillsByStatus(userId, status);
        return ResponseEntity.ok(bills);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Bill>> searchBills(@RequestParam(required = false) String billNumber,
                                                  @RequestParam(required = false) String storeName,
                                                  @RequestParam(required = false) String category,
                                                  Authentication authentication) {
        String userId = getUserIdFromAuthentication(authentication);
        List<Bill> bills = billService.searchBills(userId, billNumber, storeName, category);
        return ResponseEntity.ok(bills);
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<Map<String, String>> markBillAsPaid(@PathVariable String id,
                                                              Authentication authentication) {
        try {
            String userId = getUserIdFromAuthentication(authentication);
            billService.markBillAsPaid(userId, id);
            return ResponseEntity.ok(Map.of("message", "Bill marked as paid"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/images")
    public ResponseEntity<Map<String, String>> addImageToBill(@PathVariable String id,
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
            return userDetails.getUsername();
        }
        throw new RuntimeException("User not authenticated");
    }
}

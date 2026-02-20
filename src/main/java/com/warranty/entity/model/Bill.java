package com.warranty.entity.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "bills")
public class Bill {
    
    @Id
    private String id;
    
    @Indexed
    private String userId;
    
    private String billNumber;
    private String storeName;
    private String category;
    private LocalDate billDate;
    private LocalDate dueDate;
    private double amount;
    private String currency = "USD";
    private String description;
    private String paymentStatus = "PENDING"; // PENDING, PAID, OVERDUE
    private List<String> imageUrls;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean active = true;

    public Bill() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Bill(String userId, String billNumber, String storeName, 
               String category, LocalDate billDate, double amount) {
        this();
        this.userId = userId;
        this.billNumber = billNumber;
        this.storeName = storeName;
        this.category = category;
        this.billDate = billDate;
        this.amount = amount;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getBillNumber() {
        return billNumber;
    }

    public void setBillNumber(String billNumber) {
        this.billNumber = billNumber;
    }

    public String getStoreName() {
        return storeName;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getBillDate() {
        return billDate;
    }

    public void setBillDate(LocalDate billDate) {
        this.billDate = billDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    // Business methods
    public boolean isOverdue() {
        return dueDate != null && LocalDate.now().isAfter(dueDate) && 
               "PENDING".equals(paymentStatus);
    }

    public long getDaysUntilDue() {
        if (dueDate == null) return 0;
        return LocalDate.now().until(dueDate).getDays();
    }

    public boolean isDueSoon(int daysThreshold) {
        return getDaysUntilDue() <= daysThreshold && getDaysUntilDue() >= 0;
    }

    public void markAsPaid() {
        this.paymentStatus = "PAID";
        this.updatedAt = LocalDateTime.now();
    }
}

package com.warranty.entity.service;

import com.warranty.entity.model.Bill;
import com.warranty.entity.model.User;
import com.warranty.entity.model.Warranty;
import com.warranty.entity.repository.BillRepository;
import com.warranty.entity.repository.UserRepository;
import com.warranty.entity.repository.WarrantyRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReminderService {

    private final WarrantyRepository warrantyRepository;
    private final BillRepository billRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;

    public ReminderService(WarrantyRepository warrantyRepository, BillRepository billRepository,
                          UserRepository userRepository, JavaMailSender mailSender) {
        this.warrantyRepository = warrantyRepository;
        this.billRepository = billRepository;
        this.userRepository = userRepository;
        this.mailSender = mailSender;
    }

    @Scheduled(cron = "0 0 9 * * *") // Run daily at 9 AM
    public void sendWarrantyReminders() {
        LocalDate today = LocalDate.now();
        LocalDate weekFromNow = today.plusDays(7);
        LocalDate monthFromNow = today.plusDays(30);

        // Get all users
        List<User> users = userRepository.findAll();

        for (User user : users) {
            // Check warranties expiring in a week
            List<Warranty> expiringWarranties = warrantyRepository.findExpiringWarranties(
                user.getId(), today, weekFromNow);
            
            if (!expiringWarranties.isEmpty()) {
                sendWarrantyReminderEmail(user, expiringWarranties, 7);
            }

            // Check warranties expiring in a month
            List<Warranty> monthExpiringWarranties = warrantyRepository.findExpiringWarranties(
                user.getId(), weekFromNow, monthFromNow);
            
            if (!monthExpiringWarranties.isEmpty()) {
                sendWarrantyReminderEmail(user, monthExpiringWarranties, 30);
            }
        }
    }

    @Scheduled(cron = "0 0 9 * * *") // Run daily at 9 AM
    public void sendBillReminders() {
        LocalDate today = LocalDate.now();
        LocalDate weekFromNow = today.plusDays(7);

        // Get all users
        List<User> users = userRepository.findAll();

        for (User user : users) {
            // Check bills due in a week
            List<Bill> dueBills = billRepository.findDueBills(user.getId(), today, weekFromNow);
            
            if (!dueBills.isEmpty()) {
                sendBillReminderEmail(user, dueBills, 7);
            }

            // Check overdue bills
            List<Bill> overdueBills = billRepository.findOverdueBills(user.getId(), today);
            
            if (!overdueBills.isEmpty()) {
                sendOverdueBillReminderEmail(user, overdueBills);
            }
        }
    }

    private void sendWarrantyReminderEmail(User user, List<Warranty> warranties, int days) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Warranty Expiry Reminder - " + days + " days");
        
        StringBuilder body = new StringBuilder();
        body.append("Dear ").append(user.getFirstName()).append(",\n\n");
        body.append("The following warranties are expiring in ").append(days).append(" days:\n\n");
        
        for (Warranty warranty : warranties) {
            body.append("• ").append(warranty.getProductName())
                .append(" (Store: ").append(warranty.getStoreName())
                .append(", Expires: ").append(warranty.getExpiryDate())
                .append(")\n");
        }
        
        body.append("\nPlease take necessary action to renew or extend these warranties.\n\n");
        body.append("Best regards,\nWarranty Manager Team");
        
        message.setText(body.toString());
        
        try {
            mailSender.send(message);
        } catch (Exception e) {
            // Log error but don't throw exception
            System.err.println("Error sending warranty reminder email to " + user.getEmail() + ": " + e.getMessage());
        }
    }

    private void sendBillReminderEmail(User user, List<Bill> bills, int days) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Bill Payment Reminder - " + days + " days");
        
        StringBuilder body = new StringBuilder();
        body.append("Dear ").append(user.getFirstName()).append(",\n\n");
        body.append("The following bills are due in ").append(days).append(" days:\n\n");
        
        for (Bill bill : bills) {
            body.append("• ").append(bill.getBillNumber())
                .append(" - ").append(bill.getStoreName())
                .append(": $").append(bill.getAmount())
                .append(" (Due: ").append(bill.getDueDate())
                .append(")\n");
        }
        
        body.append("\nPlease ensure timely payment to avoid late fees.\n\n");
        body.append("Best regards,\nWarranty Manager Team");
        
        message.setText(body.toString());
        
        try {
            mailSender.send(message);
        } catch (Exception e) {
            // Log error but don't throw exception
            System.err.println("Error sending bill reminder email to " + user.getEmail() + ": " + e.getMessage());
        }
    }

    private void sendOverdueBillReminderEmail(User user, List<Bill> bills) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("URGENT: Overdue Bills");
        
        StringBuilder body = new StringBuilder();
        body.append("Dear ").append(user.getFirstName()).append(",\n\n");
        body.append("The following bills are OVERDUE and require immediate attention:\n\n");
        
        for (Bill bill : bills) {
            body.append("• ").append(bill.getBillNumber())
                .append(" - ").append(bill.getStoreName())
                .append(": $").append(bill.getAmount())
                .append(" (Was due: ").append(bill.getDueDate())
                .append(")\n");
        }
        
        body.append("\nPlease pay these bills immediately to avoid additional penalties.\n\n");
        body.append("Best regards,\nWarranty Manager Team");
        
        message.setText(body.toString());
        
        try {
            mailSender.send(message);
        } catch (Exception e) {
            // Log error but don't throw exception
            System.err.println("Error sending overdue bill reminder email to " + user.getEmail() + ": " + e.getMessage());
        }
    }
}

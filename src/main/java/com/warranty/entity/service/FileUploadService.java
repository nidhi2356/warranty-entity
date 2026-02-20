package com.warranty.entity.service;

import com.warranty.entity.model.User;
import com.warranty.entity.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class FileUploadService {

    @Value("${file.upload.path}")
    private String uploadPath;

    private final OcrService ocrService;
    private final UserRepository userRepository;

    public FileUploadService(OcrService ocrService, UserRepository userRepository) {
        this.ocrService = ocrService;
        this.userRepository = userRepository;
    }

    public String uploadFile(MultipartFile file) throws IOException {
        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null || (!contentType.equals("image/jpeg") && 
            !contentType.equals("image/jpg") && !contentType.equals("application/pdf"))) {
            throw new IllegalArgumentException("Only JPG and PDF files are allowed");
        }

        // Create upload directory if it doesn't exist
        Path uploadDir = Paths.get(uploadPath);
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        String filename = UUID.randomUUID().toString() + fileExtension;
        Path filePath = uploadDir.resolve(filename);

        // Save file
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Return the file path for storage in database
        return filename;
    }

    /**
     * Upload file with OCR processing for premium users
     * This method checks user role and provides OCR functionality only to premium users
     * 
     * @param file The file to upload
     * @param userEmail The email of the user uploading the file
     * @return Map containing file info and OCR results if applicable
     */
    public Map<String, Object> uploadFileWithOcr(MultipartFile file, String userEmail) throws IOException {
        // Check if user exists and get their role
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> result = new HashMap<>();
        
        // Upload the file first
        String filename = uploadFile(file);
        result.put("filename", filename);
        result.put("originalFilename", file.getOriginalFilename());
        result.put("fileSize", file.getSize());
        result.put("contentType", file.getContentType());
        result.put("uploadPath", filename);

        // Provide OCR functionality only to premium users
        if (user.hasOcrAccess()) {
            try {
                Map<String, Object> ocrResult = ocrService.processWarrantyDocument(file);
                result.put("ocrEnabled", true);
                result.put("ocrResult", ocrResult);
                result.put("message", "File uploaded successfully with OCR processing");
            } catch (Exception e) {
                result.put("ocrEnabled", true);
                result.put("ocrError", "OCR processing failed: " + e.getMessage());
                result.put("message", "File uploaded successfully but OCR processing failed");
            }
        } else {
            result.put("ocrEnabled", false);
            result.put("message", "File uploaded successfully. OCR feature requires premium subscription.");
        }

        return result;
    }

    public void deleteFile(String filename) {
        try {
            Path filePath = Paths.get(uploadPath, filename);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }
        } catch (IOException e) {
            // Log error but don't throw exception
            System.err.println("Error deleting file: " + filename + " - " + e.getMessage());
        }
    }

    public byte[] getFile(String filename) throws IOException {
        Path filePath = Paths.get(uploadPath, filename);
        if (!Files.exists(filePath)) {
            throw new IOException("File not found: " + filename);
        }
        return Files.readAllBytes(filePath);
    }
}

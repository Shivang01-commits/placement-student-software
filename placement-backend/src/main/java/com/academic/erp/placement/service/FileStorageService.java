package com.academic.erp.placement.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    // Only these CV formats are accepted.
    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("pdf", "doc", "docx");

    // Maximum CV size: 5 MB.
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private final Path uploadDirectory =
            Paths.get("uploads", "cvs").toAbsolutePath().normalize();

    public String storeCv(MultipartFile file) {

        // Reject empty uploads.
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please upload a CV");
        }

        // Check file size.
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "CV size must not exceed 5 MB");
        }

        // Extract and validate the extension.
        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid CV filename");
        }

        String extension = originalFilename.substring(
                originalFilename.lastIndexOf('.') + 1
        ).toLowerCase();

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only PDF, DOC and DOCX files are allowed");
        }

        // Generate a unique filename instead of trusting the user's filename.
        String storedFilename = UUID.randomUUID() + "." + extension;

        try {
            // Create the upload directory if it does not exist.
            Files.createDirectories(uploadDirectory);

            Path destination = uploadDirectory
                    .resolve(storedFilename)
                    .normalize();

            // Ensure the destination remains inside the upload directory.
            if (!destination.startsWith(uploadDirectory)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid file path");
            }

            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            // Store this relative path in the database.
            return "uploads/cvs/" + storedFilename;

        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not save the uploaded CV");
        }
    }
}

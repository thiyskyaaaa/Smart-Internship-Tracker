package com.careerai.tracker.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class ResumeStorageService {

    private final Path storageDir;

    public ResumeStorageService(@Value("${app.resume.storage-dir:uploads}") String storageDir) {
        this.storageDir = Paths.get(storageDir);
    }

    public String store(UUID applicationId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Resume file is empty");
        }

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() == null ? "resume" : file.getOriginalFilename());
        // Prevent path traversal; keep only name.
        String safeFilename = originalFilename.replaceAll("[\\\\/]+", "_");

        // Subfolder per application keeps things tidy.
        Path appFolder = storageDir.resolve(applicationId.toString());
        try {
            Files.createDirectories(appFolder);
        } catch (IOException e) {
            throw new RuntimeException("Could not create storage directory", e);
        }

        String storedFilename = UUID.randomUUID() + "-" + safeFilename;
        Path target = appFolder.resolve(storedFilename);

        try {
            file.transferTo(target);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store resume file", e);
        }

        // Store path relative to storageDir so it is portable across environments.
        return applicationId.toString() + "/" + storedFilename;
    }
}


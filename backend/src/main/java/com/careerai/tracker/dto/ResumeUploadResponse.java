package com.careerai.tracker.dto;

import java.time.Instant;
import java.util.UUID;

public class ResumeUploadResponse {
    private UUID resumeDocumentId;
    private String originalFilename;
    private String contentType;
    private Instant uploadedAt;

    public UUID getResumeDocumentId() {
        return resumeDocumentId;
    }

    public void setResumeDocumentId(UUID resumeDocumentId) {
        this.resumeDocumentId = resumeDocumentId;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(Instant uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}


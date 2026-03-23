package com.careerai.tracker.dto;

import com.careerai.tracker.model.ApplicationStage;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class ApplicationResponse {
    private UUID id;
    private String companyName;
    private String role;
    private LocalDate dateApplied;
    private Instant deadline;
    private ApplicationStage stage;
    private Instant updatedAt;
    private Instant lastRemindedAt;
    private UUID latestResumeDocumentId;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDate getDateApplied() {
        return dateApplied;
    }

    public void setDateApplied(LocalDate dateApplied) {
        this.dateApplied = dateApplied;
    }

    public Instant getDeadline() {
        return deadline;
    }

    public void setDeadline(Instant deadline) {
        this.deadline = deadline;
    }

    public ApplicationStage getStage() {
        return stage;
    }

    public void setStage(ApplicationStage stage) {
        this.stage = stage;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant getLastRemindedAt() {
        return lastRemindedAt;
    }

    public void setLastRemindedAt(Instant lastRemindedAt) {
        this.lastRemindedAt = lastRemindedAt;
    }

    public UUID getLatestResumeDocumentId() {
        return latestResumeDocumentId;
    }

    public void setLatestResumeDocumentId(UUID latestResumeDocumentId) {
        this.latestResumeDocumentId = latestResumeDocumentId;
    }
}


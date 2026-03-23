package com.careerai.tracker.dto;

import com.careerai.tracker.model.ApplicationStage;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Nullable fields enable partial updates (dragging between stages, editing company details, etc.).
 */
public class ApplicationUpdateRequest {
    private String companyName;
    private String role;
    private LocalDate dateApplied;
    private Instant deadline;
    private ApplicationStage stage;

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
}


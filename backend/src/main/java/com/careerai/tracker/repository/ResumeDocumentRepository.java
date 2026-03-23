package com.careerai.tracker.repository;

import com.careerai.tracker.model.ResumeDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResumeDocumentRepository extends JpaRepository<ResumeDocument, UUID> {
    List<ResumeDocument> findAllByApplication_Id(UUID applicationId);
    Optional<ResumeDocument> findTopByApplication_IdOrderByUploadedAtDesc(UUID applicationId);
}


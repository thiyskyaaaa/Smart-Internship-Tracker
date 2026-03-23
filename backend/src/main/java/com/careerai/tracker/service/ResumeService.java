package com.careerai.tracker.service;

import com.careerai.tracker.dto.ResumeUploadResponse;
import com.careerai.tracker.exception.ApiException;
import com.careerai.tracker.model.InternshipApplication;
import com.careerai.tracker.model.ResumeDocument;
import com.careerai.tracker.repository.ResumeDocumentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.UUID;

@Service
public class ResumeService {

    private final ApplicationService applicationService;
    private final ResumeDocumentRepository resumeDocumentRepository;
    private final ResumeStorageService resumeStorageService;

    public ResumeService(ApplicationService applicationService,
                          ResumeDocumentRepository resumeDocumentRepository,
                          ResumeStorageService resumeStorageService) {
        this.applicationService = applicationService;
        this.resumeDocumentRepository = resumeDocumentRepository;
        this.resumeStorageService = resumeStorageService;
    }

    @Transactional
    public ResumeUploadResponse uploadResume(UUID userId, UUID applicationId, MultipartFile file) {
        InternshipApplication app = applicationService.getApplicationOrThrow(userId, applicationId);

        String storedPath = resumeStorageService.store(applicationId, file);

        ResumeDocument doc = new ResumeDocument();
        doc.setApplication(app);
        doc.setOriginalFilename(file.getOriginalFilename() == null ? "resume" : file.getOriginalFilename());
        doc.setContentType(file.getContentType());
        doc.setStoredPath(storedPath);
        doc.setUploadedAt(Instant.now());

        ResumeDocument saved = resumeDocumentRepository.save(doc);

        ResumeUploadResponse resp = new ResumeUploadResponse();
        resp.setResumeDocumentId(saved.getId());
        resp.setOriginalFilename(saved.getOriginalFilename());
        resp.setContentType(saved.getContentType());
        resp.setUploadedAt(saved.getUploadedAt());
        return resp;
    }

    @Transactional
    public void deleteLatestResume(UUID userId, UUID applicationId) {
        InternshipApplication app = applicationService.getApplicationOrThrow(userId, applicationId);

        ResumeDocument existing = resumeDocumentRepository.findTopByApplication_IdOrderByUploadedAtDesc(applicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "RESUME_NOT_FOUND", "No resume found for this application"));
        resumeDocumentRepository.delete(existing);
        // Note: we keep stored files on disk for simplicity. In production you may delete the physical file too.
    }
}


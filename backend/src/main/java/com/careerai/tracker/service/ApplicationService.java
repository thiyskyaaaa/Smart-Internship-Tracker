package com.careerai.tracker.service;

import com.careerai.tracker.dto.*;
import com.careerai.tracker.exception.ApiException;
import com.careerai.tracker.model.ApplicationStage;
import com.careerai.tracker.model.InternshipApplication;
import com.careerai.tracker.model.ResumeDocument;
import com.careerai.tracker.model.User;
import com.careerai.tracker.repository.InternshipApplicationRepository;
import com.careerai.tracker.repository.ResumeDocumentRepository;
import com.careerai.tracker.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    private final UserRepository userRepository;
    private final InternshipApplicationRepository applicationRepository;
    private final ResumeDocumentRepository resumeDocumentRepository;

    public ApplicationService(UserRepository userRepository,
                               InternshipApplicationRepository applicationRepository,
                               ResumeDocumentRepository resumeDocumentRepository) {
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.resumeDocumentRepository = resumeDocumentRepository;
    }

    @Transactional
    public UserResponse createOrGetUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User u = new User();
                    u.setEmail(email);
                    u.setId(UUID.randomUUID());
                    u.setCreatedAt(Instant.now());
                    return userRepository.save(u);
                });

        return new UserResponse(user.getId(), user.getEmail());
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> listApplications(UUID userId) {
        List<InternshipApplication> apps = applicationRepository.findAllByUser_IdOrderByUpdatedAtDesc(userId);
        return apps.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public ApplicationResponse createApplication(UUID userId, ApplicationCreateRequest req) {
        User user = getUserOrThrow(userId);

        InternshipApplication app = new InternshipApplication();
        app.setUser(user);
        app.setCompanyName(req.getCompanyName());
        app.setRole(req.getRole());
        app.setDateApplied(req.getDateApplied());
        app.setDeadline(req.getDeadline());
        app.setStage(req.getStage() == null ? ApplicationStage.INTERESTED : req.getStage());

        InternshipApplication saved = applicationRepository.save(app);
        return toResponse(saved);
    }

    @Transactional
    public ApplicationResponse updateApplication(UUID userId, UUID applicationId, ApplicationUpdateRequest req) {
        InternshipApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Application not found"));

        if (!app.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "You do not own this application");
        }

        if (req.getCompanyName() != null) app.setCompanyName(req.getCompanyName());
        if (req.getRole() != null) app.setRole(req.getRole());
        if (req.getDateApplied() != null) app.setDateApplied(req.getDateApplied());
        if (req.getDeadline() != null) app.setDeadline(req.getDeadline());
        if (req.getStage() != null) app.setStage(req.getStage());

        InternshipApplication saved = applicationRepository.save(app);
        return toResponse(saved);
    }

    @Transactional
    public void deleteApplication(UUID userId, UUID applicationId) {
        InternshipApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Application not found"));

        if (!app.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "You do not own this application");
        }

        applicationRepository.delete(app);
    }

    @Transactional(readOnly = true)
    public InternshipApplication getApplicationOrThrow(UUID userId, UUID applicationId) {
        InternshipApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Application not found"));

        if (!app.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "You do not own this application");
        }
        return app;
    }

    private User getUserOrThrow(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));
    }

    private ApplicationResponse toResponse(InternshipApplication app) {
        ApplicationResponse r = new ApplicationResponse();
        r.setId(app.getId());
        r.setCompanyName(app.getCompanyName());
        r.setRole(app.getRole());
        r.setDateApplied(app.getDateApplied());
        r.setDeadline(app.getDeadline());
        r.setStage(app.getStage());
        r.setUpdatedAt(app.getUpdatedAt());
        r.setLastRemindedAt(app.getLastRemindedAt());

        return resumeDocumentRepository.findTopByApplication_IdOrderByUploadedAtDesc(app.getId())
                .map(ResumeDocument::getId)
                .map(resumeId -> {
                    r.setLatestResumeDocumentId(resumeId);
                    return r;
                })
                .orElseGet(() -> {
                    r.setLatestResumeDocumentId(null);
                    return r;
                });
    }
}


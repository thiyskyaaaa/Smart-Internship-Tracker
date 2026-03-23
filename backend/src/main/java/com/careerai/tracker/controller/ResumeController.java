package com.careerai.tracker.controller;

import com.careerai.tracker.dto.ResumeUploadResponse;
import com.careerai.tracker.exception.ApiException;
import com.careerai.tracker.service.ResumeService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping("/{applicationId}/resume")
    @ResponseStatus(HttpStatus.CREATED)
    public ResumeUploadResponse upload(@RequestHeader("X-User-Id") String userIdHeader,
                                        @PathVariable UUID applicationId,
                                        @RequestPart("file") @NotNull MultipartFile file) {
        UUID userId = parseUserId(userIdHeader);
        return resumeService.uploadResume(userId, applicationId, file);
    }

    @DeleteMapping("/{applicationId}/resume")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLatest(@RequestHeader("X-User-Id") String userIdHeader,
                               @PathVariable UUID applicationId) {
        UUID userId = parseUserId(userIdHeader);
        resumeService.deleteLatestResume(userId, applicationId);
    }

    private UUID parseUserId(String headerValue) {
        try {
            return UUID.fromString(headerValue);
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_USER_ID", "Invalid X-User-Id header (expected UUID)");
        }
    }
}


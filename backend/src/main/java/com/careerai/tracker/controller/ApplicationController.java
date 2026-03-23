package com.careerai.tracker.controller;

import com.careerai.tracker.dto.*;
import com.careerai.tracker.exception.ApiException;
import com.careerai.tracker.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping
    public List<ApplicationResponse> list(@RequestHeader("X-User-Id") String userIdHeader) {
        UUID userId = parseUserId(userIdHeader);
        return applicationService.listApplications(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse create(@RequestHeader("X-User-Id") String userIdHeader,
                                        @Valid @RequestBody ApplicationCreateRequest req) {
        UUID userId = parseUserId(userIdHeader);
        return applicationService.createApplication(userId, req);
    }

    @PutMapping("/{applicationId}")
    public ApplicationResponse update(@RequestHeader("X-User-Id") String userIdHeader,
                                        @PathVariable UUID applicationId,
                                        @RequestBody ApplicationUpdateRequest req) {
        UUID userId = parseUserId(userIdHeader);
        return applicationService.updateApplication(userId, applicationId, req);
    }

    @DeleteMapping("/{applicationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader("X-User-Id") String userIdHeader,
                        @PathVariable UUID applicationId) {
        UUID userId = parseUserId(userIdHeader);
        applicationService.deleteApplication(userId, applicationId);
    }

    private UUID parseUserId(String headerValue) {
        try {
            return UUID.fromString(headerValue);
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_USER_ID", "Invalid X-User-Id header (expected UUID)");
        }
    }
}


package com.careerai.tracker.controller;

import com.careerai.tracker.dto.UserCreateRequest;
import com.careerai.tracker.dto.UserResponse;
import com.careerai.tracker.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final ApplicationService applicationService;

    public UserController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createOrGetUser(@Valid @RequestBody UserCreateRequest req) {
        return applicationService.createOrGetUser(req.getEmail().trim().toLowerCase());
    }
}


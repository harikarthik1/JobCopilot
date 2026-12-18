package com.resumestudio.application.controller;

import com.resumestudio.application.dto.ApplicationDtos;
import com.resumestudio.application.entity.ApplicationChannel;
import com.resumestudio.application.entity.ApplicationStatus;
import com.resumestudio.application.service.ApplicationService;
import com.resumestudio.auth.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @PostMapping
    public ResponseEntity<ApplicationDtos.ApplicationResponse> createApplication(
            @Valid @RequestBody ApplicationDtos.CreateApplicationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.createApplication(SecurityUtils.getCurrentUserId(), request));
    }

    @GetMapping
    public ResponseEntity<Page<ApplicationDtos.ApplicationResponse>> listApplications(
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) ApplicationChannel channel,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                applicationService.listApplications(SecurityUtils.getCurrentUserId(), status, channel, pageable)
        );
    }

    @GetMapping("/lookup")
    public ResponseEntity<List<ApplicationDtos.ApplicationResponse>> lookupApplications(
            @RequestParam("q") String query
    ) {
        return ResponseEntity.ok(
                applicationService.lookupApplications(SecurityUtils.getCurrentUserId(), query)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApplicationDtos.ApplicationResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ApplicationDtos.UpdateStatusRequest request
    ) {
        return ResponseEntity.ok(
                applicationService.updateStatus(SecurityUtils.getCurrentUserId(), id, request)
        );
    }

    @GetMapping("/{id}/audit-logs")
    public ResponseEntity<List<ApplicationDtos.AuditLogResponse>> getAuditLogs(@PathVariable UUID id) {
        return ResponseEntity.ok(
                applicationService.getAuditLogs(SecurityUtils.getCurrentUserId(), id)
        );
    }
}

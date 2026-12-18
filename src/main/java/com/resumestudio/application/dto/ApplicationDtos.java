package com.resumestudio.application.dto;

import com.resumestudio.application.entity.ApplicationChannel;
import com.resumestudio.application.entity.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ApplicationDtos {

    private ApplicationDtos() {
    }

    public record CreateApplicationRequest(
            UUID templateId,
            @NotBlank(message = "Company name is required")
            String companyName,
            @NotBlank(message = "Role title is required")
            String roleTitle,
            String location,
            @NotNull(message = "Application channel is required")
            ApplicationChannel applicationChannel,
            String sourceUrl,
            String rawJdText,
            List<String> extractedSkills,
            List<String> matchedSkills,
            List<String> missingSkills,
            Integer atsMatchScore,
            String recruiterName,
            String recruiterEmail,
            String recruiterPhone,
            String gmailThreadId,
            Map<String, Object> tailoredContentJson,
            String outreachDraft,
            Instant followUpDueAt
    ) {
    }

    public record UpdateStatusRequest(
            @NotNull(message = "Target status is required")
            ApplicationStatus status,
            String notes
    ) {
    }

    public record ApplicationResponse(
            UUID id,
            UUID userId,
            UUID templateId,
            String companyName,
            String roleTitle,
            String location,
            ApplicationChannel applicationChannel,
            String sourceUrl,
            String rawJdText,
            List<String> extractedSkills,
            List<String> matchedSkills,
            List<String> missingSkills,
            Integer atsMatchScore,
            String recruiterName,
            String recruiterEmail,
            String recruiterPhone,
            String gmailThreadId,
            Map<String, Object> tailoredContentJson,
            String outreachDraft,
            String driveFileId,
            String driveFileUrl,
            ApplicationStatus status,
            Map<String, Object> interviewPrepGuide,
            Instant appliedAt,
            Instant followUpDueAt,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record AuditLogResponse(
            UUID id,
            UUID applicationId,
            ApplicationStatus fromStatus,
            ApplicationStatus toStatus,
            String notes,
            Instant changedAt
    ) {
    }
}

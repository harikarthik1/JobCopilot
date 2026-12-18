package com.resumestudio.profile.dto;

import com.resumestudio.profile.entity.EmbeddingStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class ProfileDtos {

    private ProfileDtos() {
    }

    public record UpdateProfileRequest(
            String headline,
            String summary
    ) {
    }

    public record ExperienceRequest(
            @NotBlank(message = "Company name is required")
            String companyName,
            @NotBlank(message = "Role title is required")
            String roleTitle,
            String location,
            String startDate,
            String endDate,
            List<String> bullets,
            Integer displayOrder
    ) {
    }

    public record ExperienceResponse(
            UUID id,
            String companyName,
            String roleTitle,
            String location,
            String startDate,
            String endDate,
            List<String> bullets,
            int displayOrder,
            EmbeddingStatus embeddingStatus,
            Instant updatedAt
    ) {
    }

    public record ProjectRequest(
            @NotBlank(message = "Project title is required")
            String title,
            List<String> techStack,
            String liveUrl,
            String repoUrl,
            List<String> bullets,
            Integer displayOrder
    ) {
    }

    public record ProjectResponse(
            UUID id,
            String title,
            List<String> techStack,
            String liveUrl,
            String repoUrl,
            List<String> bullets,
            int displayOrder,
            EmbeddingStatus embeddingStatus,
            Instant updatedAt
    ) {
    }

    public record SkillRequest(
            @NotBlank(message = "Skill category is required")
            String category,
            @NotNull(message = "Skills list is required")
            List<String> skills,
            Integer displayOrder
    ) {
    }

    public record SkillResponse(
            UUID id,
            String category,
            List<String> skills,
            int displayOrder
    ) {
    }

    public record EducationRequest(
            @NotBlank(message = "Institution is required")
            String institution,
            @NotBlank(message = "Degree is required")
            String degree,
            String duration,
            String score,
            Integer displayOrder
    ) {
    }

    public record EducationResponse(
            UUID id,
            String institution,
            String degree,
            String duration,
            String score,
            int displayOrder
    ) {
    }

    public record MasterProfileResponse(
            UUID id,
            UUID userId,
            String headline,
            String summary,
            EmbeddingStatus embeddingStatus,
            Instant updatedAt,
            List<ExperienceResponse> experiences,
            List<ProjectResponse> projects,
            List<SkillResponse> skills,
            List<EducationResponse> educations
    ) {
    }

    public record ParsedResumeTextResponse(
            String fileName,
            String contentType,
            int characterCount,
            String rawText
    ) {
    }
}

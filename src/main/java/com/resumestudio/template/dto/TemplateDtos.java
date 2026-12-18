package com.resumestudio.template.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.UUID;

public final class TemplateDtos {

    private TemplateDtos() {
    }

    public record CreateTemplateRequest(
            @NotBlank(message = "Template name is required")
            String templateName,
            @NotBlank(message = "HTML content is required")
            String htmlContent,
            boolean isDefault
    ) {
    }

    public record TemplateResponse(
            UUID id,
            String templateName,
            String sanitizedHtml,
            boolean isDefault,
            Instant createdAt,
            Instant updatedAt
    ) {
    }
}

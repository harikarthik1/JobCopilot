package com.resumestudio.template.service;

import com.resumestudio.template.dto.TailoredResumeContentDto;
import com.resumestudio.template.dto.TemplateDtos;
import com.resumestudio.template.entity.ResumeTemplate;
import com.resumestudio.template.repository.ResumeTemplateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumeTemplateServiceTest {

    @Mock
    private ResumeTemplateRepository templateRepository;

    private ResumeTemplateService service;

    @BeforeEach
    void setUp() {
        service = new ResumeTemplateService(templateRepository);
    }

    @Test
    void sanitizeHtml_stripsScriptIframeAndEventHandlersWhilePreservingStyle() {
        String maliciousHtml = """
                <html>
                <head>
                    <style>body { font-family: sans-serif; color: #111; }</style>
                    <script>alert('xss')</script>
                </head>
                <body onload="evil()">
                    <h1 onclick="steal()">{{fullName}}</h1>
                    <iframe src="https://evil.example.com"></iframe>
                    <a href="javascript:alert(1)">Bad Link</a>
                </body>
                </html>
                """;

        String sanitized = service.sanitizeHtml(maliciousHtml);

        assertFalse(sanitized.contains("<script"), "Script tags must be stripped");
        assertFalse(sanitized.contains("<iframe"), "Iframe tags must be stripped");
        assertFalse(sanitized.contains("onload"), "on* attributes must be stripped");
        assertFalse(sanitized.contains("onclick"), "on* attributes must be stripped");
        assertFalse(sanitized.contains("javascript:"), "javascript: URLs must be stripped");
        assertTrue(sanitized.contains("<style>"), "Safe <style> blocks must be preserved");
        assertTrue(sanitized.contains("{{fullName}}"), "Mustache placeholders must be preserved");
    }

    @Test
    void renderWithMustache_rendersPlaceholdersCleanly() {
        String templateHtml = """
                <html>
                <body>
                    <h1>{{fullName}}</h1>
                    <p>{{headline}}</p>
                    {{#experiences}}
                    <div>{{roleTitle}} at {{companyName}}</div>
                    {{/experiences}}
                </body>
                </html>
                """;

        String rendered = service.renderWithMustache(templateHtml, TailoredResumeContentDto.sample());

        assertTrue(rendered.contains("Alex Rivera"));
        assertTrue(rendered.contains("Senior Backend Engineer"));
        assertTrue(rendered.contains("Senior Software Engineer at Acme Cloud"));
    }

    @Test
    void exportPdf_returnsValidPdfBytesStartingWithPdfHeader() {
        UUID userId = UUID.randomUUID();
        UUID templateId = UUID.randomUUID();
        String rawTemplate = """
                <html>
                <head><style>body { font-family: sans-serif; }</style></head>
                <body>
                    <h1>{{fullName}}</h1>
                    <p>{{summary}}</p>
                    <ul>
                    {{#experiences}}
                        <li>{{roleTitle}} - {{companyName}}</li>
                    {{/experiences}}
                    </ul>
                </body>
                </html>
                """;
        String sanitized = service.sanitizeHtml(rawTemplate);

        ResumeTemplate entity = ResumeTemplate.builder()
                .id(templateId)
                .userId(userId)
                .templateName("Clean ATS")
                .sanitizedHtml(sanitized)
                .isDefault(true)
                .build();

        when(templateRepository.findByIdAndUserId(templateId, userId)).thenReturn(Optional.of(entity));

        byte[] pdfBytes = service.exportPdf(userId, templateId, TailoredResumeContentDto.sample());

        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 100, "Generated PDF should be non-empty");
        String header = new String(pdfBytes, 0, 4, StandardCharsets.US_ASCII);
        assertEquals("%PDF", header, "PDF byte stream must start with %PDF");
    }

    @Test
    void createTemplate_sanitizesAndPersistsAfterDryRun() {
        UUID userId = UUID.randomUUID();
        TemplateDtos.CreateTemplateRequest request = new TemplateDtos.CreateTemplateRequest(
                "Modern",
                "<html><body><h1>{{fullName}}</h1><script>bad()</script></body></html>",
                false
        );

        when(templateRepository.save(any(ResumeTemplate.class))).thenAnswer(inv -> {
            ResumeTemplate saved = inv.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });

        TemplateDtos.TemplateResponse response = service.createTemplate(userId, request);

        assertNotNull(response.id());
        assertEquals("Modern", response.templateName());
        assertFalse(response.sanitizedHtml().contains("<script"));
    }
}

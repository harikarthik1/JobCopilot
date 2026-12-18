package com.resumestudio.template.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.resumestudio.common.exception.BadRequestException;
import com.resumestudio.common.exception.ResourceNotFoundException;
import com.resumestudio.template.dto.TailoredResumeContentDto;
import com.resumestudio.template.dto.TemplateDtos;
import com.resumestudio.template.entity.ResumeTemplate;
import com.resumestudio.template.repository.ResumeTemplateRepository;
import com.samskivert.mustache.Mustache;
import com.samskivert.mustache.MustacheException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Entities;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ResumeTemplateService {

    private static final String DANGEROUS_TAGS_SELECTOR =
            "script, iframe, object, embed, applet, frame, frameset, base";

    private final ResumeTemplateRepository templateRepository;
    private final Mustache.Compiler mustacheCompiler;

    public ResumeTemplateService(ResumeTemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
        this.mustacheCompiler = Mustache.compiler().defaultValue("");
    }

    @Transactional
    public TemplateDtos.TemplateResponse createTemplate(UUID userId, TemplateDtos.CreateTemplateRequest request) {
        String sanitizedHtml = sanitizeHtml(request.htmlContent());

        // Dry-run JMustache render with dummy sample data to catch syntax errors early
        renderWithMustache(sanitizedHtml, TailoredResumeContentDto.sample());

        if (request.isDefault()) {
            clearDefaultTemplates(userId);
        }

        ResumeTemplate template = ResumeTemplate.builder()
                .userId(userId)
                .templateName(request.templateName().trim())
                .sanitizedHtml(sanitizedHtml)
                .isDefault(request.isDefault())
                .build();

        return toResponse(templateRepository.save(template));
    }

    @Transactional(readOnly = true)
    public List<TemplateDtos.TemplateResponse> listTemplates(UUID userId) {
        return templateRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TemplateDtos.TemplateResponse setDefaultTemplate(UUID userId, UUID templateId) {
        ResumeTemplate target = findOwnedTemplate(userId, templateId);
        clearDefaultTemplates(userId);
        target.setDefault(true);
        return toResponse(templateRepository.save(target));
    }

    @Transactional(readOnly = true)
    public String previewHtml(UUID userId, UUID templateId, TailoredResumeContentDto content) {
        ResumeTemplate template = findOwnedTemplate(userId, templateId);
        return renderWithMustache(template.getSanitizedHtml(), content);
    }

    @Transactional(readOnly = true)
    public byte[] exportPdf(UUID userId, UUID templateId, TailoredResumeContentDto content) {
        String renderedHtml = previewHtml(userId, templateId, content);
        return convertHtmlToPdf(renderedHtml);
    }

    public String sanitizeHtml(String rawHtml) {
        if (rawHtml == null || rawHtml.isBlank()) {
            throw new BadRequestException("HTML template content must not be blank");
        }

        Document doc = Jsoup.parse(rawHtml);
        doc.select(DANGEROUS_TAGS_SELECTOR).remove();

        for (Element element : doc.getAllElements()) {
            List<String> attributesToRemove = new ArrayList<>();
            for (Attribute attr : element.attributes()) {
                String key = attr.getKey().toLowerCase(Locale.ROOT);
                String val = attr.getValue() != null ? attr.getValue().trim().toLowerCase(Locale.ROOT) : "";
                if (key.startsWith("on")) {
                    attributesToRemove.add(attr.getKey());
                } else if ((key.equals("href") || key.equals("src") || key.equals("action"))
                        && (val.startsWith("javascript:") || val.startsWith("vbscript:") || val.startsWith("data:text/html"))) {
                    attributesToRemove.add(attr.getKey());
                }
            }
            attributesToRemove.forEach(element::removeAttr);
        }

        // Output well-formed XHTML so OpenHTMLToPDF can parse it reliably
        doc.outputSettings()
                .syntax(Document.OutputSettings.Syntax.xml)
                .escapeMode(Entities.EscapeMode.xhtml)
                .prettyPrint(false);

        return doc.html();
    }

    public String renderWithMustache(String templateHtml, TailoredResumeContentDto content) {
        try {
            return mustacheCompiler.compile(templateHtml).execute(content);
        } catch (MustacheException ex) {
            throw new BadRequestException("Invalid Mustache template syntax: " + ex.getMessage());
        }
    }

    public byte[] convertHtmlToPdf(String xhtmlContent) {
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(xhtmlContent, null);
            builder.toStream(os);
            builder.run();
            return os.toByteArray();
        } catch (Exception ex) {
            throw new BadRequestException("Failed to generate PDF from template: " + ex.getMessage());
        }
    }

    private ResumeTemplate findOwnedTemplate(UUID userId, UUID templateId) {
        return templateRepository.findByIdAndUserId(templateId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume template not found"));
    }

    private void clearDefaultTemplates(UUID userId) {
        List<ResumeTemplate> defaults = templateRepository.findByUserIdAndIsDefaultTrue(userId);
        for (ResumeTemplate existing : defaults) {
            existing.setDefault(false);
        }
        templateRepository.saveAll(defaults);
    }

    private TemplateDtos.TemplateResponse toResponse(ResumeTemplate t) {
        return new TemplateDtos.TemplateResponse(
                t.getId(),
                t.getTemplateName(),
                t.getSanitizedHtml(),
                t.isDefault(),
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }
}

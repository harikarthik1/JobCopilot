package com.resumestudio.template.controller;

import com.resumestudio.auth.security.SecurityUtils;
import com.resumestudio.template.dto.TailoredResumeContentDto;
import com.resumestudio.template.dto.TemplateDtos;
import com.resumestudio.template.service.ResumeTemplateService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/templates")
public class ResumeTemplateController {

    private final ResumeTemplateService templateService;

    public ResumeTemplateController(ResumeTemplateService templateService) {
        this.templateService = templateService;
    }

    @PostMapping
    public ResponseEntity<TemplateDtos.TemplateResponse> createTemplate(
            @Valid @RequestBody TemplateDtos.CreateTemplateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(templateService.createTemplate(SecurityUtils.getCurrentUserId(), request));
    }

    @GetMapping
    public ResponseEntity<List<TemplateDtos.TemplateResponse>> listTemplates() {
        return ResponseEntity.ok(templateService.listTemplates(SecurityUtils.getCurrentUserId()));
    }

    @PatchMapping("/{id}/default")
    public ResponseEntity<TemplateDtos.TemplateResponse> setDefaultTemplate(@PathVariable UUID id) {
        return ResponseEntity.ok(templateService.setDefaultTemplate(SecurityUtils.getCurrentUserId(), id));
    }

    @PostMapping(value = "/{id}/preview", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> previewHtml(
            @PathVariable UUID id,
            @RequestBody TailoredResumeContentDto content
    ) {
        String html = templateService.previewHtml(SecurityUtils.getCurrentUserId(), id, content);
        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(html);
    }

    @PostMapping(value = "/{id}/export-pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> exportPdf(
            @PathVariable UUID id,
            @RequestBody TailoredResumeContentDto content
    ) {
        byte[] pdfBytes = templateService.exportPdf(SecurityUtils.getCurrentUserId(), id, content);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename("resume.pdf").build());
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }
}

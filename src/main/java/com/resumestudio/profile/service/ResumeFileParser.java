package com.resumestudio.profile.service;

import com.resumestudio.common.exception.BadRequestException;
import com.resumestudio.profile.dto.ProfileDtos;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

@Component
public class ResumeFileParser {

    private static final String PDF_CONTENT_TYPE = "application/pdf";
    private static final String DOCX_CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    public ProfileDtos.ParsedResumeTextResponse extractText(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file must not be empty");
        }

        String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "unknown";
        String lowerName = originalFilename.toLowerCase(Locale.ROOT);
        String contentType = file.getContentType() != null ? file.getContentType().toLowerCase(Locale.ROOT) : "";

        try {
            String extractedText;
            if (lowerName.endsWith(".pdf") || contentType.equals(PDF_CONTENT_TYPE)) {
                extractedText = extractPdfText(file.getBytes());
            } else if (lowerName.endsWith(".docx") || contentType.equals(DOCX_CONTENT_TYPE)) {
                extractedText = extractDocxText(file.getInputStream());
            } else {
                throw new BadRequestException("Unsupported file format. Only PDF and DOCX files are supported.");
            }

            String normalized = extractedText != null ? extractedText.trim() : "";
            return new ProfileDtos.ParsedResumeTextResponse(
                    originalFilename,
                    file.getContentType(),
                    normalized.length(),
                    normalized
            );
        } catch (IOException ex) {
            throw new BadRequestException("Failed to extract text from file: " + ex.getMessage());
        }
    }

    private String extractPdfText(byte[] bytes) throws IOException {
        try (PDDocument document = PDDocument.load(bytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String extractDocxText(InputStream inputStream) throws IOException {
        try (XWPFDocument document = new XWPFDocument(inputStream);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return extractor.getText();
        }
    }
}

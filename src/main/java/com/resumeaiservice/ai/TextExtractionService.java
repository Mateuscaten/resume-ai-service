package com.resumeaiservice.ai;

import com.resumeaiservice.ai.dto.TextExtractionResponse;
import com.resumeaiservice.common.BadRequestException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class TextExtractionService {

    private final int previewChars;

    public TextExtractionService(@Value("${app.ai.preview-max-chars:12000}") int previewChars) {
        this.previewChars = previewChars;
    }

    public TextExtractionResponse extractPreview(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Arquivo obrigatório.");
        }

        String fileName = file.getOriginalFilename();
        String extension = getFileExtension(fileName);

        String extractedText;
        try {
            extractedText = switch (extension) {
                case "txt" -> extractTxt(file);
                case "pdf" -> extractPdf(file);
                case "docx" -> extractDocx(file);
                default -> throw new BadRequestException("Formato não suportado. Use PDF, DOCX ou TXT.");
            };
        } catch (IOException ex) {
            throw new BadRequestException("Falha ao extrair texto do arquivo.");
        }

        if (!StringUtils.hasText(extractedText)) {
            throw new BadRequestException("Não foi possível extrair texto do arquivo.");
        }

        String normalized = extractedText.trim();
        boolean truncated = normalized.length() > previewChars;
        String preview = truncated ? normalized.substring(0, previewChars) : normalized;

        return new TextExtractionResponse(fileName, preview, normalized.length(), truncated);
    }

    private String extractTxt(MultipartFile file) throws IOException {
        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }

    private String extractPdf(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String extractDocx(MultipartFile file) throws IOException {
        try (XWPFDocument document = new XWPFDocument(file.getInputStream());
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return extractor.getText();
        }
    }

    private String getFileExtension(String fileName) {
        if (!StringUtils.hasText(fileName) || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}

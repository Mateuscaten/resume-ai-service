package com.resumeaiservice.ai;

import com.resumeaiservice.ai.dto.AiGenerateFromTextRequest;
import com.resumeaiservice.ai.dto.AiGenerateFromTopicRequest;
import com.resumeaiservice.ai.dto.AiSummaryResponse;
import com.resumeaiservice.ai.dto.TextExtractionResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final TextExtractionService textExtractionService;
    private final AiService aiService;

    public AiController(TextExtractionService textExtractionService, AiService aiService) {
        this.textExtractionService = textExtractionService;
        this.aiService = aiService;
    }

    @PostMapping(value = "/extract-text", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public TextExtractionResponse extractText(@RequestParam("file") MultipartFile file) {
        return textExtractionService.extractPreview(file);
    }

    @PostMapping("/summaries/from-text")
    public AiSummaryResponse generateFromText(@Valid @RequestBody AiGenerateFromTextRequest request) {
        return aiService.generateFromText(request);
    }

    @PostMapping("/summaries/from-topic")
    public AiSummaryResponse generateFromTopic(@Valid @RequestBody AiGenerateFromTopicRequest request) {
        return aiService.generateFromTopic(request);
    }
}

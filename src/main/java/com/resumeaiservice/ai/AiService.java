package com.resumeaiservice.ai;

import com.resumeaiservice.ai.dto.AiGenerateFromTextRequest;
import com.resumeaiservice.ai.dto.AiGenerateFromTopicRequest;
import com.resumeaiservice.ai.dto.AiSummaryResponse;
import com.resumeaiservice.ai.dto.ContentGeneratorResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeaiservice.domain.SummaryOrigin;
import com.resumeaiservice.web.dto.SummaryResponse;
import com.resumeaiservice.web.dto.SummaryUpsertRequest;
import com.resumeaiservice.service.SummaryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AiService {

    private final ContentGeneratorClient contentGeneratorClient;
    private final AiPromptBuilder promptBuilder;
    private final SummaryService summaryService;
    private final ObjectMapper objectMapper;

    public AiService(
            ContentGeneratorClient contentGeneratorClient,
            AiPromptBuilder promptBuilder,
            SummaryService summaryService,
            ObjectMapper objectMapper
    ) {
        this.contentGeneratorClient = contentGeneratorClient;
        this.promptBuilder = promptBuilder;
        this.summaryService = summaryService;
        this.objectMapper = objectMapper;
    }

    public AiSummaryResponse generateFromText(AiGenerateFromTextRequest request) {
        String prompt = promptBuilder.fromText(request.text());
        ContentGeneratorResponse aiResponse = contentGeneratorClient.generateSummary(prompt);
        StructuredAiResult parsed = parseStructuredResult(aiResponse.text());
        Set<String> finalTags = mergeTags(request.tags(), parsed.tags());
        String resolvedTitle = StringUtils.hasText(request.title()) ? request.title().trim() : parsed.title();

        boolean save = Boolean.TRUE.equals(request.saveAsLessonSummary());
        SummaryResponse savedSummary = save
                ? summaryService.create(new SummaryUpsertRequest(
                request.lessonId(),
                resolvedTitle,
                parsed.summary(),
                SummaryOrigin.FILE,
                finalTags))
                : null;

        return new AiSummaryResponse(
                parsed.summary(),
                finalTags,
                aiResponse.promptTokens(),
                aiResponse.replyTokens(),
                save,
                savedSummary
        );
    }

    public AiSummaryResponse generateFromTopic(AiGenerateFromTopicRequest request) {
        String prompt = promptBuilder.fromTopic(request.topic());
        ContentGeneratorResponse aiResponse = contentGeneratorClient.generateSummary(prompt);
        StructuredAiResult parsed = parseStructuredResult(aiResponse.text());
        Set<String> finalTags = mergeTags(request.tags(), parsed.tags());
        String resolvedTitle = StringUtils.hasText(request.title())
                ? request.title().trim()
                : (StringUtils.hasText(parsed.title()) ? parsed.title() : request.topic());

        boolean save = Boolean.TRUE.equals(request.saveAsLessonSummary());
        SummaryResponse savedSummary = save
                ? summaryService.create(new SummaryUpsertRequest(
                request.lessonId(),
                resolvedTitle,
                parsed.summary(),
                SummaryOrigin.TOPIC,
                finalTags))
                : null;

        return new AiSummaryResponse(
                parsed.summary(),
                finalTags,
                aiResponse.promptTokens(),
                aiResponse.replyTokens(),
                save,
                savedSummary
        );
    }

    private StructuredAiResult parseStructuredResult(String rawText) {
        if (!StringUtils.hasText(rawText)) {
            return new StructuredAiResult("", "", Set.of());
        }

        String candidate = stripCodeFence(rawText);
        try {
            Map<String, Object> root = objectMapper.readValue(candidate, new TypeReference<>() {
            });
            String title = extractString(root.get("title")).trim();
            String introduction = extractString(root.get("introduction")).trim();
            String conclusion = extractString(root.get("conclusion")).trim();
            List<StructuredSection> sections = extractSections(root.get("sections"));
            Set<String> tags = extractTags(root.get("tags"));

            String summary = buildSummaryText(title, introduction, sections, conclusion);
            if (StringUtils.hasText(summary)) {
                return new StructuredAiResult(title, summary.trim(), tags);
            }

            String legacySummary = extractString(root.get("summary"));
            if (StringUtils.hasText(legacySummary)) {
                return new StructuredAiResult(title, legacySummary.trim(), tags);
            }
        } catch (Exception ignored) {

        }

        return new StructuredAiResult("", rawText.trim(), Set.of());
    }

    private String stripCodeFence(String rawText) {
        String value = rawText.trim();
        if (value.startsWith("```")) {
            int firstBreak = value.indexOf('\n');
            int lastFence = value.lastIndexOf("```");
            if (firstBreak > -1 && lastFence > firstBreak) {
                return value.substring(firstBreak + 1, lastFence).trim();
            }
        }
        return value;
    }

    private String extractString(Object value) {
        if (value == null) {
            return "";
        }
        return value.toString();
    }

    private List<StructuredSection> extractSections(Object value) {
        if (!(value instanceof Iterable<?> items)) {
            return List.of();
        }

        List<StructuredSection> sections = new ArrayList<>();
        for (Object item : items) {
            if (!(item instanceof Map<?, ?> sectionMapRaw)) {
                continue;
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> sectionMap = (Map<String, Object>) sectionMapRaw;

            String title = extractString(sectionMap.get("title")).trim();
            String content = extractString(sectionMap.get("content")).trim();
            List<String> examples = extractExamples(sectionMap.get("examples"));

            if (StringUtils.hasText(title) || StringUtils.hasText(content) || !examples.isEmpty()) {
                sections.add(new StructuredSection(title, content, examples));
            }
        }
        return sections;
    }

    private List<String> extractExamples(Object value) {
        if (!(value instanceof Iterable<?> items)) {
            return List.of();
        }

        List<String> examples = new ArrayList<>();
        for (Object item : items) {
            if (item == null) {
                continue;
            }
            String example = item.toString().trim();
            if (StringUtils.hasText(example)) {
                examples.add(example);
            }
        }
        return examples;
    }

    private String buildSummaryText(
            String title,
            String introduction,
            List<StructuredSection> sections,
            String conclusion
    ) {
        StringBuilder builder = new StringBuilder();

        if (StringUtils.hasText(title)) {
            builder.append("# ").append(title).append("\n\n");
        }

        if (StringUtils.hasText(introduction)) {
            builder.append("## Introdução\n");
            builder.append(introduction).append("\n\n");
        }

        for (int i = 0; i < sections.size(); i++) {
            StructuredSection section = sections.get(i);
            builder.append("## Seção ").append(i + 1);
            if (StringUtils.hasText(section.title())) {
                builder.append(" - ").append(section.title());
            }
            builder.append("\n");

            if (StringUtils.hasText(section.content())) {
                builder.append("**Descrição:** ").append(section.content()).append("\n");
            }

            if (!section.examples().isEmpty()) {
                builder.append("**Exemplos:**\n");
                for (String example : section.examples()) {
                    builder.append("- ").append(example).append("\n");
                }
            }
            builder.append("\n");
        }

        if (StringUtils.hasText(conclusion)) {
            builder.append("## Conclusão\n");
            builder.append(conclusion).append("\n");
        }

        return builder.toString().trim();
    }

    private Set<String> extractTags(Object value) {
        if (!(value instanceof Iterable<?> items)) {
            return Set.of();
        }

        Set<String> tags = new LinkedHashSet<>();
        for (Object item : items) {
            if (item == null) {
                continue;
            }
            String normalized = normalizeTag(item.toString());
            if (StringUtils.hasText(normalized)) {
                tags.add(normalized);
            }
        }
        return tags;
    }

    private Set<String> mergeTags(Set<String> requestTags, Set<String> generatedTags) {
        Set<String> merged = new LinkedHashSet<>();
        if (generatedTags != null) {
            generatedTags.stream()
                    .map(this::normalizeTag)
                    .filter(StringUtils::hasText)
                    .forEach(merged::add);
        }
        if (requestTags != null) {
            requestTags.stream()
                    .map(this::normalizeTag)
                    .filter(StringUtils::hasText)
                    .forEach(merged::add);
        }
        return merged;
    }

    private String normalizeTag(String tag) {
        if (!StringUtils.hasText(tag)) {
            return "";
        }
        return tag.trim().toLowerCase(Locale.ROOT);
    }

    private record StructuredAiResult(String title, String summary, Set<String> tags) {
    }

    private record StructuredSection(String title, String content, List<String> examples) {
    }
}

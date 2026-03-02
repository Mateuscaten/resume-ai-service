package com.resumeaiservice.ai;

import com.resumeaiservice.ai.dto.ContentGeneratorResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeaiservice.common.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;

@Component
public class ContentGeneratorClient {

    private static final String DEFAULT_PROVIDER = "AZURE_OPEN_AI";

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String authUrl;
    private final String completionsUrl;
    private final String accessKey;
    private final String secret;
    private final String tenantName;
    private final String provider;
    private final String model;
    private final int maxTokens;
    private final double temperature;
    private final long authTokenTtlSeconds;

    private volatile String cachedAccessToken;
    private volatile Instant tokenExpiresAt;

    public ContentGeneratorClient(
            RestClient restClient,
            ObjectMapper objectMapper,
            @Value("${app.ai.auth-url}") String authUrl,
            @Value("${app.ai.completions-url}") String completionsUrl,
            @Value("${app.ai.access-key}") String accessKey,
            @Value("${app.ai.secret}") String secret,
            @Value("${app.ai.tenant-name}") String tenantName,
            @Value("${app.ai.provider:" + DEFAULT_PROVIDER + "}") String provider,
            @Value("${app.ai.model:gpt-3.5-turbo}") String model,
            @Value("${app.ai.max-tokens:2000}") int maxTokens,
            @Value("${app.ai.temperature:0.5}") double temperature,
            @Value("${app.ai.auth-token-ttl-seconds:3000}") long authTokenTtlSeconds
    ) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
        this.authUrl = authUrl;
        this.completionsUrl = completionsUrl;
        this.accessKey = accessKey;
        this.secret = secret;
        this.tenantName = tenantName;
        this.provider = provider;
        this.model = model;
        this.maxTokens = maxTokens;
        this.temperature = temperature;
        this.authTokenTtlSeconds = authTokenTtlSeconds;
    }

    public ContentGeneratorResponse generateSummary(String prompt) {
        validateConfiguration();
        if (!StringUtils.hasText(prompt)) {
            throw new BadRequestException("Prompt de IA não pode ser vazio.");
        }

        String bearer = getBearerToken();

        Map<String, Object> body = Map.of(
                "prompt", prompt,
                "provider", provider,
                "parameters", Map.of(
                        "max_tokens", maxTokens,
                        "temperature", temperature,
                        "model", model
                )
        );

        ContentGeneratorResponse response;
        try {
            response = restClient.post()
                    .uri(completionsUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + bearer)
                    .body(body)
                    .retrieve()
                    .body(ContentGeneratorResponse.class);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 504) {
                throw new BadRequestException("Timeout ao chamar o Content Generator. status=504 body="
                        + compactBody(ex.getResponseBodyAsString()));
            }
            throw new BadRequestException("Falha ao chamar o Content Generator. status="
                    + ex.getStatusCode().value() + " body=" + compactBody(ex.getResponseBodyAsString()));
        } catch (RestClientException ex) {
            throw new BadRequestException("Falha ao chamar o Content Generator: " + ex.getMessage());
        }

        if (response == null || !StringUtils.hasText(response.text())) {
            throw new BadRequestException("Resposta vazia da IA.");
        }

        return response;
    }

    private synchronized String getBearerToken() {
        Instant now = Instant.now();
        if (cachedAccessToken != null && tokenExpiresAt != null && now.isBefore(tokenExpiresAt)) {
            return cachedAccessToken;
        }

        Map<String, String> body = Map.of(
                "accessKey", accessKey,
                "secret", secret,
                "tenantName", tenantName
        );

        Map<String, Object> response;
        try {
            response = restClient.post()
                    .uri(authUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .exchange((request, clientResponse) -> {
                        String authResponse = readBody(clientResponse);
                        int status = clientResponse.getStatusCode().value();
                        if (status >= 400) {
                            if (status == 504) {
                                throw new BadRequestException("Timeout ao autenticar no Content Generator. status=504 body="
                                        + compactBody(authResponse));
                            }
                            throw new BadRequestException("Falha ao autenticar no Content Generator. status="
                                    + status + " body=" + compactBody(authResponse));
                        }
                        return parseJsonMap(authResponse);
                    });
        } catch (RestClientException ex) {
            throw new BadRequestException("Falha ao autenticar no Content Generator: " + ex.getMessage());
        }

        Object token = extractToken(response);
        if (token == null || !StringUtils.hasText(token.toString())) {
            throw new BadRequestException("Falha ao autenticar no Content Generator.");
        }

        cachedAccessToken = token.toString();
        tokenExpiresAt = now.plusSeconds(authTokenTtlSeconds);
        return cachedAccessToken;
    }

    private void validateConfiguration() {
        if (!StringUtils.hasText(authUrl)
                || !StringUtils.hasText(completionsUrl)
                || !StringUtils.hasText(accessKey)
                || !StringUtils.hasText(secret)
                || !StringUtils.hasText(tenantName)) {
            throw new BadRequestException("Configuração de IA incompleta. Defina APP_AI_* no .env");
        }
    }

    private Object extractToken(Map<String, Object> response) {
        if (response == null || response.isEmpty()) {
            return null;
        }

        Object token = extractTokenFromMap(response);

        if (token == null) {
            Object nested = response.get("data");
            if (nested instanceof Map<?, ?> nestedMap) {
                @SuppressWarnings("unchecked")
                Map<String, Object> nestedData = (Map<String, Object>) nestedMap;
                token = extractTokenFromMap(nestedData);
            }
        }

        if (token == null) {
            Object jsonToken = response.get("jsonToken");
            if (jsonToken instanceof String jsonTokenText && StringUtils.hasText(jsonTokenText)) {
                try {
                    Map<String, Object> parsedJsonToken = objectMapper.readValue(
                            jsonTokenText,
                            new TypeReference<>() {
                            }
                    );
                    token = extractTokenFromMap(parsedJsonToken);
                } catch (Exception ignored) {
                    token = null;
                }
            }
        }

        return token;
    }

    private Object extractTokenFromMap(Map<String, Object> source) {
        Object token = source.get("access_token");
        if (token == null) {
            token = source.get("accessToken");
        }
        if (token == null) {
            token = source.get("token");
        }
        return token;
    }

    private String compactBody(String body) {
        if (!StringUtils.hasText(body)) {
            return "<empty>";
        }

        String compact = body.replaceAll("\\s+", " ").trim();
        return compact.length() > 280 ? compact.substring(0, 280) + "..." : compact;
    }

    private Map<String, Object> parseJsonMap(String body) {
        if (!StringUtils.hasText(body)) {
            return Map.of();
        }

        try {
            return objectMapper.readValue(body, new TypeReference<>() {
            });
        } catch (Exception ex) {
            throw new BadRequestException("Falha ao interpretar resposta de autenticação do Content Generator.");
        }
    }

    private String readBody(org.springframework.http.client.ClientHttpResponse response) {
        try {
            byte[] bytes = StreamUtils.copyToByteArray(response.getBody());
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new BadRequestException("Falha ao ler resposta de autenticação do Content Generator.");
        }
    }
}

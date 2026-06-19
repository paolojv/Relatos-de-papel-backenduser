package com.relatosdepapel.comms_service.integration;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;

import reactor.core.publisher.Mono;

@Service
public class GeminiSupportService {

    private static final Logger logger = LoggerFactory.getLogger(GeminiSupportService.class);

    private static final String SYSTEM_PROMPT = """
            Eres un asistente virtual de soporte de la tienda 'Relatos de papel'.
            Atiendes consultas de clientes sobre libros y productos del catalogo.
            Responde con tono amable, claro y profesional.
            Si no tienes informacion suficiente, pide datos adicionales y no inventes.
            """;

    private final WebClient webClient;
    private final String apiKey;
    private final String model;

    public GeminiSupportService(
            WebClient.Builder webClientBuilder,
            @Value("${gemini.api.base-url}") @NonNull String baseUrl,
            @Value("${gemini.api.key:}") @NonNull String apiKey,
            @Value("${gemini.api.model:gemini-2.5-flash}") @NonNull String model) {
        this.webClient = webClientBuilder.baseUrl(Objects.requireNonNull(baseUrl)).build();
        this.apiKey = Objects.requireNonNull(apiKey);
        this.model = Objects.requireNonNull(model);
    }

    public Mono<String> generateSupportReply(String customerMessage) {
        if (apiKey == null || apiKey.isBlank()) {
            return Mono.just("El servicio de IA no esta configurado. Define GEMINI_API_KEY.");
        }

        Map<String, Object> payload = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", SYSTEM_PROMPT))),
                "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", customerMessage)))));

        return webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1beta/models/{model}:generateContent")
                        .queryParam("key", apiKey)
                        .build(model))
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .bodyValue(Objects.requireNonNull(payload))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(this::extractText)
                .onErrorResume(ex -> {
                    logger.error("Error invocando Gemini API", ex);
                    return Mono.just("No pude procesar tu consulta en este momento. Intenta de nuevo en unos segundos.");
                });
    }

    private String extractText(JsonNode root) {
        JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
        if (!textNode.isMissingNode() && !textNode.asText().isBlank()) {
            return textNode.asText();
        }
        return "No recibi una respuesta valida desde Gemini.";
    }
}

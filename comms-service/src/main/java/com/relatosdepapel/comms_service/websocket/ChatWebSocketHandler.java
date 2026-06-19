package com.relatosdepapel.comms_service.websocket;

import java.io.IOException;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.relatosdepapel.comms_service.integration.GeminiSupportService;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(ChatWebSocketHandler.class);

    private final GeminiSupportService geminiSupportService;
    private final ObjectMapper objectMapper;

    public ChatWebSocketHandler(GeminiSupportService geminiSupportService, ObjectMapper objectMapper) {
        this.geminiSupportService = geminiSupportService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) throws Exception {
        session.sendMessage(new TextMessage("Bienvenido al soporte de Relatos de papel. ¿En que te ayudo?"));
    }

    @Override
    protected void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) {
        String userMessage = extractUserMessage(message.getPayload());
        if (userMessage == null || userMessage.isBlank()) {
            sendSafe(session, "No pude leer tu mensaje. Envia texto plano o JSON con el campo 'message'.");
            return;
        }

        geminiSupportService.generateSupportReply(userMessage)
                .subscribe(
                        reply -> sendSafe(session, reply),
                        error -> {
                            logger.error("Error procesando mensaje de chat", error);
                            sendSafe(session, "No pude responder en este momento.");
                        });
    }

    @Override
    public void handleTransportError(@NonNull WebSocketSession session, @NonNull Throwable exception) throws Exception {
        logger.warn("Error de transporte en websocket sessionId={}", session.getId(), exception);
        if (session.isOpen()) {
            session.close(Objects.requireNonNull(CloseStatus.SERVER_ERROR));
        }
    }

    private String extractUserMessage(String payload) {
        if (payload == null) {
            return null;
        }

        String trimmed = payload.trim();
        if (trimmed.isEmpty()) {
            return null;
        }

        if (!trimmed.startsWith("{")) {
            return trimmed;
        }

        try {
            JsonNode root = objectMapper.readTree(trimmed);
            JsonNode messageNode = root.path("message");
            if (!messageNode.isMissingNode() && !messageNode.asText().isBlank()) {
                return messageNode.asText();
            }
            JsonNode textNode = root.path("text");
            if (!textNode.isMissingNode() && !textNode.asText().isBlank()) {
                return textNode.asText();
            }
            return null;
        } catch (IOException ex) {
            return trimmed;
        }
    }

    private void sendSafe(WebSocketSession session, String replyText) {
        if (!session.isOpen()) {
            return;
        }

        synchronized (session) {
            try {
                CharSequence safeReply = replyText == null ? "" : replyText;
                session.sendMessage(new TextMessage(safeReply));
            } catch (IOException ex) {
                logger.error("No se pudo enviar mensaje websocket sessionId={}", session.getId(), ex);
            }
        }
    }
}

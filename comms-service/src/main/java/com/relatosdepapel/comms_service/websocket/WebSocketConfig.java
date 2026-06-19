package com.relatosdepapel.comms_service.websocket;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final ChatWebSocketHandler chatWebSocketHandler;
    private final String websocketPath;

    public WebSocketConfig(
            ChatWebSocketHandler chatWebSocketHandler,
            @Value("${chat.websocket.path:/ws/support}") String websocketPath) {
        this.chatWebSocketHandler = chatWebSocketHandler;
        this.websocketPath = websocketPath;
    }

    @Override
    public void registerWebSocketHandlers(@NonNull WebSocketHandlerRegistry registry) {
        registry.addHandler(Objects.requireNonNull(chatWebSocketHandler), websocketPath)
                .setAllowedOriginPatterns("*");
    }
}

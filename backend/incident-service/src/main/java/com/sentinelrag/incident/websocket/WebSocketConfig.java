package com.sentinelrag.incident.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final WarRoomWebSocketHandler warRoomHandler;

    public WebSocketConfig(WarRoomWebSocketHandler warRoomHandler) {
        this.warRoomHandler = warRoomHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(warRoomHandler, "/ws/war-room/{incidentId}")
                .setAllowedOrigins("*");
    }
}

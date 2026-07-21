package com.sentinelrag.incident.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sentinelrag.incident.entity.WarRoomMessage;
import com.sentinelrag.incident.repository.WarRoomMessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WarRoomWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(WarRoomWebSocketHandler.class);
    private final Map<String, Set<WebSocketSession>> rooms = new ConcurrentHashMap<>();
    private final WarRoomMessageRepository messageRepository;
    private final ObjectMapper objectMapper;

    public WarRoomWebSocketHandler(WarRoomMessageRepository messageRepository) {
        this.messageRepository = messageRepository;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String incidentId = extractIncidentId(session);
        if (incidentId == null) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }

        rooms.computeIfAbsent(incidentId, k -> ConcurrentHashMap.newKeySet()).add(session);
        log.info("Session {} joined war room {}", session.getId(), incidentId);

        // Send recent message history
        List<WarRoomMessage> history = messageRepository
                .findByIncidentIdOrderByCreatedAtAsc(UUID.fromString(incidentId));
        for (WarRoomMessage msg : history) {
            Map<String, Object> msgMap = Map.of(
                    "id", msg.getId().toString(),
                    "incidentId", msg.getIncidentId().toString(),
                    "senderId", msg.getSenderId() != null ? msg.getSenderId().toString() : "",
                    "senderName", msg.getSenderName() != null ? msg.getSenderName() : "System",
                    "content", msg.getContent(),
                    "messageType", msg.getMessageType() != null ? msg.getMessageType() : "CHAT",
                    "createdAt", msg.getCreatedAt().toString(),
                    "type", "history"
            );
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(msgMap)));
        }

        // Send join notification
        Map<String, Object> joinMsg = Map.of(
                "type", "system",
                "content", "A user joined the war room",
                "createdAt", Instant.now().toString()
        );
        broadcast(incidentId, objectMapper.writeValueAsString(joinMsg), null);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String incidentId = extractIncidentId(session);
        if (incidentId == null) return;

        Map<String, Object> payload = objectMapper.readValue(message.getPayload(), Map.class);
        String content = (String) payload.getOrDefault("content", "");
        String senderName = (String) payload.getOrDefault("senderName", "Anonymous");
        String senderId = (String) payload.getOrDefault("senderId", "");

        // Persist message
        WarRoomMessage warRoomMessage = new WarRoomMessage();
        warRoomMessage.setIncidentId(UUID.fromString(incidentId));
        warRoomMessage.setSenderId(senderId.isEmpty() ? null : UUID.fromString(senderId));
        warRoomMessage.setSenderName(senderName);
        warRoomMessage.setContent(content);
        warRoomMessage.setMessageType("CHAT");
        warRoomMessage.setCreatedAt(Instant.now());
        warRoomMessage = messageRepository.save(warRoomMessage);

        // Broadcast to all sessions in the room
        Map<String, Object> broadcastMsg = Map.of(
                "id", warRoomMessage.getId().toString(),
                "incidentId", incidentId,
                "senderId", senderId,
                "senderName", senderName,
                "content", content,
                "messageType", "CHAT",
                "createdAt", warRoomMessage.getCreatedAt().toString(),
                "type", "message"
        );
        broadcast(incidentId, objectMapper.writeValueAsString(broadcastMsg), null);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String incidentId = extractIncidentId(session);
        if (incidentId != null) {
            Set<WebSocketSession> sessions = rooms.get(incidentId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    rooms.remove(incidentId);
                }
            }
            log.info("Session {} left war room {}", session.getId(), incidentId);
        }
    }

    private void broadcast(String incidentId, String message, WebSocketSession exclude) {
        Set<WebSocketSession> sessions = rooms.get(incidentId);
        if (sessions == null) return;
        TextMessage textMessage = new TextMessage(message);
        for (WebSocketSession s : sessions) {
            if (s.isOpen() && (exclude == null || !s.equals(exclude))) {
                try {
                    s.sendMessage(textMessage);
                } catch (Exception e) {
                    log.error("Failed to send message to session {}", s.getId(), e);
                }
            }
        }
    }

    private String extractIncidentId(WebSocketSession session) {
        String path = session.getUri() != null ? session.getUri().getPath() : "";
        String[] parts = path.split("/");
        if (parts.length > 0) {
            return parts[parts.length - 1];
        }
        return null;
    }
}

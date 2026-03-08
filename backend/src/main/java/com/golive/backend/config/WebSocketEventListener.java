package com.golive.backend.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketEventListener {

    private final SimpMessageSendingOperations messagingTemplate;

    // Track active viewers per stream
    private final Map<Long, Integer> streamViewerCounts = new ConcurrentHashMap<>();

    // Track which stream each session is watching
    private final Map<String, Long> sessionStreamMap = new ConcurrentHashMap<>();

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        log.info("WebSocket connection established");
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();

        // Remove viewer from stream
        Long streamId = sessionStreamMap.remove(sessionId);
        if (streamId != null) {
            decrementViewerCount(streamId);
        }

        log.info("WebSocket connection closed: {}", sessionId);
    }

    public void addViewerToStream(String sessionId, Long streamId) {
        // Remove from previous stream if exists
        Long previousStreamId = sessionStreamMap.get(sessionId);
        if (previousStreamId != null && !previousStreamId.equals(streamId)) {
            decrementViewerCount(previousStreamId);
        }

        // Add to new stream
        sessionStreamMap.put(sessionId, streamId);
        incrementViewerCount(streamId);
    }

    private void incrementViewerCount(Long streamId) {
        int newCount = streamViewerCounts.merge(streamId, 1, Integer::sum);
        broadcastViewerCount(streamId, newCount);
    }

    private void decrementViewerCount(Long streamId) {
        int newCount = streamViewerCounts.compute(streamId, (k, v) -> {
            if (v == null || v <= 1) return 0;
            return v - 1;
        });
        broadcastViewerCount(streamId, newCount);
    }

    private void broadcastViewerCount(Long streamId, int count) {
        messagingTemplate.convertAndSend(
                "/topic/stream/" + streamId + "/viewers",
                Map.of("viewerCount", count)
        );
    }

    public int getViewerCount(Long streamId) {
        return streamViewerCounts.getOrDefault(streamId, 0);
    }
}
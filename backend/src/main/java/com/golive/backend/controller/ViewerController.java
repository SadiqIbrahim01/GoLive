package com.golive.backend.controller;

import com.golive.backend.config.WebSocketEventListener;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ViewerController {

    private final WebSocketEventListener webSocketEventListener;

    @MessageMapping("/stream/{streamId}/join")
    public void joinStream(
            @DestinationVariable Long streamId,
            SimpMessageHeaderAccessor headerAccessor
    ) {
        String sessionId = headerAccessor.getSessionId();
        webSocketEventListener.addViewerToStream(sessionId, streamId);
    }
}
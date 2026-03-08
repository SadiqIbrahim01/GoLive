package com.golive.backend.controller;

import com.golive.backend.dto.request.ChatMessageRequest;
import com.golive.backend.dto.response.ChatMessageResponse;
import com.golive.backend.dto.response.MessageResponse;
import com.golive.backend.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @MessageMapping("/chat/{streamId}")
    public void sendMessage(
            @DestinationVariable Long streamId,
            @Payload ChatMessageRequest request,
            Principal principal
    ) {
        chatService.sendMessage(principal.getName(), streamId, request);
    }

    @RestController
    @RequestMapping("/api/v1/chat")
    @RequiredArgsConstructor
    public static class ChatRestController {

        private final ChatService chatService;

        @GetMapping("/stream/{streamId}")
        public ResponseEntity<Page<ChatMessageResponse>> getMessages(
                @PathVariable Long streamId,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "50") int size
        ) {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<ChatMessageResponse> messages = chatService.getMessages(streamId, pageable);
            return ResponseEntity.ok(messages);
        }

        @DeleteMapping("/{messageId}")
        public ResponseEntity<MessageResponse> deleteMessage(
                @AuthenticationPrincipal String username,
                @PathVariable Long messageId
        ) {
            MessageResponse response = chatService.deleteMessage(username, messageId);
            return ResponseEntity.ok(response);
        }
    }
}
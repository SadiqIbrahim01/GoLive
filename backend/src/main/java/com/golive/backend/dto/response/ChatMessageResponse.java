package com.golive.backend.dto.response;

import com.golive.backend.domain.stream.ChatMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessageResponse {

    private Long id;
    private Long streamId;
    private Long userId;
    private String username;
    private String message;
    private Boolean isDeleted;
    private LocalDateTime createdAt;

    public static ChatMessageResponse fromChatMessage(ChatMessage chatMessage) {
        return ChatMessageResponse.builder()
                .id(chatMessage.getId())
                .streamId(chatMessage.getStream().getId())
                .userId(chatMessage.getUser().getId())
                .username(chatMessage.getUser().getUsername())
                .message(chatMessage.getMessage())
                .isDeleted(chatMessage.getIsDeleted())
                .createdAt(chatMessage.getCreatedAt())
                .build();
    }
}
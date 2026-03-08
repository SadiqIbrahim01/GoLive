package com.golive.backend.service;

import com.golive.backend.domain.stream.ChatMessage;
import com.golive.backend.domain.stream.Stream;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.request.ChatMessageRequest;
import com.golive.backend.dto.response.ChatMessageResponse;
import com.golive.backend.dto.response.MessageResponse;
import com.golive.backend.repository.ChatMessageRepository;
import com.golive.backend.repository.StreamRepository;
import com.golive.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final StreamRepository streamRepository;
    private final UserRepository userRepository;
    private final SimpMessageSendingOperations messagingTemplate;

    @Transactional
    public ChatMessageResponse sendMessage(String username, Long streamId, ChatMessageRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Stream stream = streamRepository.findById(streamId)
                .orElseThrow(() -> new RuntimeException("Stream not found"));

        // Rate limiting: Check if user sent too many messages recently (5 per 10 seconds)
        LocalDateTime tenSecondsAgo = LocalDateTime.now().minusSeconds(10);
        long recentMessageCount = chatMessageRepository.countRecentMessagesByUser(
                user.getId(), streamId, tenSecondsAgo
        );

        if (recentMessageCount >= 5) {
            throw new RuntimeException("You are sending messages too fast. Please slow down.");
        }

        // Create chat message
        ChatMessage chatMessage = ChatMessage.builder()
                .stream(stream)
                .user(user)
                .message(request.getMessage())
                .build();

        chatMessage = chatMessageRepository.save(chatMessage);

        // Broadcast message via WebSocket
        ChatMessageResponse response = ChatMessageResponse.fromChatMessage(chatMessage);
        messagingTemplate.convertAndSend("/topic/stream/" + streamId + "/chat", response);

        return response;
    }

    @Transactional(readOnly = true)
    public Page<ChatMessageResponse> getMessages(Long streamId, Pageable pageable) {
        return chatMessageRepository.findByStreamIdAndIsDeletedFalse(streamId, pageable)
                .map(ChatMessageResponse::fromChatMessage);
    }

    @Transactional
    public MessageResponse deleteMessage(String username, Long messageId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ChatMessage chatMessage = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        // Check permissions: message owner, stream owner, or moderator/admin
        boolean isOwner = chatMessage.getUser().getId().equals(user.getId());
        boolean isStreamOwner = chatMessage.getStream().getUser().getId().equals(user.getId());
        boolean isModerator = user.canModerate();

        if (!isOwner && !isStreamOwner && !isModerator) {
            throw new RuntimeException("You don't have permission to delete this message");
        }

        // Mark as deleted
        chatMessage.delete(user);
        chatMessageRepository.save(chatMessage);

        // Broadcast deletion via WebSocket
        messagingTemplate.convertAndSend(
                "/topic/stream/" + chatMessage.getStream().getId() + "/chat/delete",
                chatMessage.getId()
        );

        return MessageResponse.of("Message deleted successfully");
    }
}
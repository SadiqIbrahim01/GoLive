package com.golive.backend.domain.notification;

public enum NotificationType {
    STREAM_LIVE,           // "X went live!"
    NEW_FOLLOWER,          // "Y followed you"
    STREAM_MILESTONE,      // "You reached 100 viewers!"
    CHAT_MENTION,          // "@username mentioned you"
    SYSTEM                 // Platform announcements
}
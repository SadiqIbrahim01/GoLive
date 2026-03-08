package com.golive.backend.controller;

import com.golive.backend.domain.stream.Stream;
import com.golive.backend.domain.stream.StreamStatus;
import com.golive.backend.repository.StreamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/api/v1/webhooks/stream")
@RequiredArgsConstructor
public class WebhookController {

    private final StreamRepository streamRepository;

    /**
     * Webhook endpoint called by media server to verify stream key before accepting RTMP connection
     * Media server expects 200 OK for valid key, 4xx/5xx for invalid
     */
    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyStreamKey(@RequestBody Map<String, String> payload) {
        String streamKey = payload.get("streamKey");  // ✅ Changed from "name" to "streamKey"
        log.info("📡 Webhook: Verifying stream key: {}", streamKey);

        if (streamKey == null || streamKey.isEmpty()) {
            log.warn("❌ Stream key is null or empty");
            return ResponseEntity.badRequest()
                    .body(Map.of("valid", false, "error", "Stream key is required"));
        }

        Optional<Stream> streamOpt = streamRepository.findByStreamKey(streamKey);

        if (streamOpt.isEmpty()) {
            log.warn("❌ Invalid stream key: {}", streamKey);
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("valid", false, "error", "Invalid stream key"));
        }

        Stream stream = streamOpt.get();
        log.info("✅ Valid stream key for user: {} (streamId: {})", stream.getUser().getUsername(), stream.getId());

        return ResponseEntity.ok(Map.of(
                "valid", true,
                "streamId", stream.getId(),
                "userId", stream.getUser().getId(),  // ✅ Added userId (Node.js expects this)
                "username", stream.getUser().getUsername()
        ));
    }

    /**
     * Webhook endpoint called by media server when stream publishing starts
     */
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> streamStart(@RequestBody Map<String, String> payload) {
        String streamKey = payload.get("streamKey");  // ✅ Changed from "name" to "streamKey"
        log.info("▶️  Webhook: Stream starting: {}", streamKey);

        if (streamKey == null || streamKey.isEmpty()) {
            log.warn("❌ Stream key is null or empty");
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "error", "Stream key is required"));
        }

        Optional<Stream> streamOpt = streamRepository.findByStreamKey(streamKey);

        if (streamOpt.isEmpty()) {
            log.warn("❌ Stream not found for key: {}", streamKey);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "error", "Stream not found"));
        }

        Stream stream = streamOpt.get();

        // Update stream status to LIVE
        stream.setStatus(StreamStatus.LIVE);
        stream.setStartedAt(LocalDateTime.now());
        stream.setViewerCount(0);
        streamRepository.save(stream);

        log.info("✅ Stream {} is now LIVE (user: {})", stream.getId(), stream.getUser().getUsername());

        return ResponseEntity.ok(Map.of(
                "success", true,
                "streamId", stream.getId(),
                "status", "LIVE"
        ));
    }

    /**
     * Webhook endpoint called by media server when stream publishing ends
     */
    @PostMapping("/end")
    public ResponseEntity<Map<String, Object>> streamEnd(@RequestBody Map<String, String> payload) {
        String streamKey = payload.get("streamKey");  // ✅ Changed from "name" to "streamKey"
        log.info("⏹️  Webhook: Stream ending: {}", streamKey);

        if (streamKey == null || streamKey.isEmpty()) {
            log.warn("❌ Stream key is null or empty");
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "error", "Stream key is required"));
        }

        Optional<Stream> streamOpt = streamRepository.findByStreamKey(streamKey);

        if (streamOpt.isEmpty()) {
            log.warn("❌ Stream not found for key: {}", streamKey);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "error", "Stream not found"));
        }

        Stream stream = streamOpt.get();

        // Update stream status to ENDED
        stream.setStatus(StreamStatus.ENDED);
        stream.setEndedAt(LocalDateTime.now());
        streamRepository.save(stream);

        log.info("✅ Stream {} ended (user: {}, duration: {} minutes)",
                stream.getId(),
                stream.getUser().getUsername(),
                stream.getStartedAt() != null ?
                        java.time.Duration.between(stream.getStartedAt(), stream.getEndedAt()).toMinutes() : 0);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "streamId", stream.getId(),
                "status", "ENDED"
        ));
    }

    /**
     * Webhook endpoint called by media server when VOD recording is complete
     */
    @PostMapping("/recording-complete")
    public ResponseEntity<Map<String, Object>> recordingComplete(@RequestBody Map<String, Object> payload) {
        String streamKey = (String) payload.get("streamKey");
        log.info("🎬 Webhook: Recording complete for: {}", streamKey);

        if (streamKey == null || streamKey.isEmpty()) {
            log.warn("❌ Stream key is null or empty");
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "error", "Stream key is required"));
        }

        Optional<Stream> streamOpt = streamRepository.findByStreamKey(streamKey);

        if (streamOpt.isEmpty()) {
            log.warn("❌ Stream not found for key: {}", streamKey);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "error", "Stream not found"));
        }

        Stream stream = streamOpt.get();

        // Update VOD metadata
        stream.setVodUrl((String) payload.get("vodUrl"));
        stream.setThumbnailUrls((String) payload.get("thumbnailUrls"));
        stream.setDurationSeconds((Integer) payload.get("durationSeconds"));

        // Handle fileSizeBytes as either Integer or Long
        Object fileSizeObj = payload.get("fileSizeBytes");
        if (fileSizeObj instanceof Integer) {
            stream.setFileSizeBytes(((Integer) fileSizeObj).longValue());
        } else if (fileSizeObj instanceof Long) {
            stream.setFileSizeBytes((Long) fileSizeObj);
        }

        stream.setRecordingPath((String) payload.get("recordingPath"));

        // Set status to ARCHIVED if recording was enabled
        if (stream.getIsRecorded()) {
            stream.setStatus(StreamStatus.ARCHIVED);
        }

        streamRepository.save(stream);

        log.info("✅ VOD metadata saved for stream {} (duration: {}s, size: {} MB)",
                stream.getId(),
                stream.getDurationSeconds(),
                stream.getFileSizeBytes() != null ? stream.getFileSizeBytes() / 1024 / 1024 : 0);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "streamId", stream.getId(),
                "status", "ARCHIVED"
        ));
    }
}
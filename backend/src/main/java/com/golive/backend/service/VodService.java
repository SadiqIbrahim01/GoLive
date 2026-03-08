package com.golive.backend.service;

import com.golive.backend.domain.stream.Stream;
import com.golive.backend.domain.stream.StreamStatus;
import com.golive.backend.dto.response.MessageResponse;
import com.golive.backend.dto.response.StreamResponse;
import com.golive.backend.exception.StreamNotFoundException;
import com.golive.backend.exception.UnauthorizedStreamAccessException;
import com.golive.backend.repository.StreamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VodService {

    private final StreamRepository streamRepository;
    private final AuditService auditService;

    /**
     * Get all archived (VOD) streams
     */
    @Transactional(readOnly = true)
    public Page<StreamResponse> getAllVods(Pageable pageable) {
        return streamRepository.findByStatusAndDeletedAtIsNull(StreamStatus.ARCHIVED, pageable)
                .map(StreamResponse::fromStream);
    }

    /**
     * Get VODs for a specific user
     */
    @Transactional(readOnly = true)
    public Page<StreamResponse> getUserVods(Long userId, Pageable pageable) {
        return streamRepository.findByUserIdAndStatusAndDeletedAtIsNull(userId, StreamStatus.ARCHIVED, pageable)
                .map(StreamResponse::fromStream);
    }

    /**
     * Get VODs for a specific category
     */
    @Transactional(readOnly = true)
    public Page<StreamResponse> getCategoryVods(Long categoryId, Pageable pageable) {
        return streamRepository.findByCategoryIdAndStatusAndDeletedAtIsNull(categoryId, StreamStatus.ARCHIVED, pageable)
                .map(StreamResponse::fromStream);
    }

    /**
     * Get single VOD by ID
     */
    @Transactional(readOnly = true)
    public StreamResponse getVodById(Long id) {
        Stream stream = streamRepository.findById(id)
                .orElseThrow(() -> new StreamNotFoundException("VOD not found"));

        if (stream.getStatus() != StreamStatus.ARCHIVED) {
            throw new StreamNotFoundException("Stream is not a VOD");
        }

        if (stream.isDeleted()) {
            throw new StreamNotFoundException("VOD has been deleted");
        }

        return StreamResponse.fromStream(stream);
    }

    /**
     * Get VOD for a specific stream (by stream ID)
     */
    @Transactional(readOnly = true)
    public StreamResponse getVodForStream(Long streamId) {
        Stream stream = streamRepository.findById(streamId)
                .orElseThrow(() -> new StreamNotFoundException("Stream not found"));

        if (!stream.getIsRecorded()) {
            throw new RuntimeException("This stream was not recorded");
        }

        if (stream.getVodUrl() == null) {
            throw new RuntimeException("VOD is still processing");
        }

        return StreamResponse.fromStream(stream);
    }

    /**
     * Search VODs by title
     */
    @Transactional(readOnly = true)
    public Page<StreamResponse> searchVods(String query, Pageable pageable) {
        return streamRepository.searchArchivedStreams(query, pageable)
                .map(StreamResponse::fromStream);
    }

    /**
     * Soft delete a VOD (streamer only)
     */
    @Transactional
    public MessageResponse deleteVod(String username, Long vodId) {
        Stream stream = streamRepository.findById(vodId)
                .orElseThrow(() -> new StreamNotFoundException("VOD not found"));

        if (!stream.getUser().getUsername().equals(username)) {
            throw new UnauthorizedStreamAccessException("You can only delete your own VODs");
        }

        if (stream.getStatus() != StreamStatus.ARCHIVED) {
            throw new RuntimeException("Can only delete archived streams");
        }

        if (stream.isDeleted()) {
            throw new RuntimeException("VOD is already deleted");
        }

        // Soft delete
        stream.softDelete();
        streamRepository.save(stream);

        auditService.logAction(stream.getUser().getId(), "VOD_DELETED", "Stream", stream.getId(),
                "Soft deleted VOD: " + stream.getTitle());

        log.info("🗑️  VOD soft deleted: {} (user: {}, grace period: 7 days)",
                stream.getId(), username);

        return MessageResponse.of("VOD deleted. You have 7 days to restore it before permanent deletion.");
    }

    /**
     * Restore a soft-deleted VOD
     */
    @Transactional
    public MessageResponse restoreVod(String username, Long vodId) {
        Stream stream = streamRepository.findById(vodId)
                .orElseThrow(() -> new StreamNotFoundException("VOD not found"));

        if (!stream.getUser().getUsername().equals(username)) {
            throw new UnauthorizedStreamAccessException("You can only restore your own VODs");
        }

        if (!stream.isDeleted()) {
            throw new RuntimeException("VOD is not deleted");
        }

        // Check if still within grace period
        if (stream.canBeHardDeleted()) {
            throw new RuntimeException("VOD grace period has expired. Cannot restore.");
        }

        // Restore
        stream.restore();
        streamRepository.save(stream);

        auditService.logAction(stream.getUser().getId(), "VOD_RESTORED", "Stream", stream.getId(),
                "Restored VOD: " + stream.getTitle());

        log.info("♻️  VOD restored: {} (user: {})", stream.getId(), username);

        return MessageResponse.of("VOD restored successfully");
    }

    /**
     * Get user's deleted VODs (within grace period)
     */
    @Transactional(readOnly = true)
    public Page<StreamResponse> getUserDeletedVods(String username, Pageable pageable) {
        return streamRepository.findDeletedVodsByUsername(username, pageable)
                .map(StreamResponse::fromStream);
    }

    /**
     * Hard delete VODs past grace period (called by cleanup job)
     */
    @Transactional
    public int hardDeleteExpiredVods() {
        LocalDateTime gracePeriodEnd = LocalDateTime.now().minusDays(7);
        List<Stream> expiredVods = streamRepository.findVodsDeletedBefore(gracePeriodEnd);

        int count = 0;
        for (Stream vod : expiredVods) {
            try {
                // Delete physical file
                if (vod.getRecordingPath() != null) {
                    deleteRecordingFiles(vod.getRecordingPath());
                }

                // Delete database record
                streamRepository.delete(vod);
                count++;

                log.info("🗑️  Hard deleted expired VOD: {} (deleted on: {})",
                        vod.getId(), vod.getDeletedAt());
            } catch (Exception e) {
                log.error("❌ Failed to hard delete VOD {}: {}", vod.getId(), e.getMessage());
            }
        }

        if (count > 0) {
            log.info("✅ Hard deleted {} expired VODs", count);
        }

        return count;
    }

    /**
     * Enforce retention policies (delete VODs older than retention days)
     */
    @Transactional
    public int enforceRetentionPolicies() {
        List<Stream> allVods = streamRepository.findByStatusAndDeletedAtIsNull(StreamStatus.ARCHIVED);

        int count = 0;
        for (Stream vod : allVods) {
            if (vod.shouldBeDeleted(vod.getVodRetentionDays())) {
                try {
                    // Soft delete first
                    vod.softDelete();
                    streamRepository.save(vod);
                    count++;

                    log.info("🗑️  Retention policy: Soft deleted VOD {} (ended: {}, retention: {} days)",
                            vod.getId(), vod.getEndedAt(), vod.getVodRetentionDays());
                } catch (Exception e) {
                    log.error("❌ Failed to apply retention policy to VOD {}: {}",
                            vod.getId(), e.getMessage());
                }
            }
        }

        if (count > 0) {
            log.info("✅ Applied retention policy to {} VODs", count);
        }

        return count;
    }

    /**
     * Delete recording files from disk
     */
    private void deleteRecordingFiles(String recordingPath) {
        try {
            File recordingFile = new File(recordingPath);
            if (recordingFile.exists()) {
                // Delete the recording file
                recordingFile.delete();

                // Delete parent directory (contains thumbnails)
                File parentDir = recordingFile.getParentFile();
                if (parentDir != null && parentDir.exists()) {
                    deleteDirectory(parentDir);
                }

                log.info("✅ Deleted recording files: {}", recordingPath);
            }
        } catch (Exception e) {
            log.error("❌ Failed to delete recording files: {}", e.getMessage());
        }
    }

    /**
     * Recursively delete directory
     */
    private void deleteDirectory(File directory) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    deleteDirectory(file);
                } else {
                    file.delete();
                }
            }
        }
        directory.delete();
    }
}
package com.golive.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Scheduled job for VOD cleanup and retention policy enforcement
 *
 * Runs daily at 3:00 AM to:
 * 1. Hard delete VODs past 7-day grace period
 * 2. Soft delete VODs past retention policy
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VodCleanupService {

    private final VodService vodService;

    /**
     * Hard delete VODs that have been soft-deleted for more than 7 days
     * Runs daily at 3:00 AM
     */
    @Scheduled(cron = "0 0 3 * * *") // 3:00 AM daily
    public void hardDeleteExpiredVods() {
        log.info("🧹 Starting VOD cleanup job - Hard delete expired VODs");

        try {
            int deletedCount = vodService.hardDeleteExpiredVods();

            if (deletedCount > 0) {
                log.info("✅ VOD cleanup completed - {} VODs permanently deleted", deletedCount);
            } else {
                log.info("✅ VOD cleanup completed - No expired VODs to delete");
            }
        } catch (Exception e) {
            log.error("❌ VOD cleanup failed: {}", e.getMessage(), e);
        }
    }

    /**
     * Soft delete VODs past their retention policy
     * Runs daily at 3:30 AM
     */
    @Scheduled(cron = "0 30 3 * * *") // 3:30 AM daily
    public void enforceRetentionPolicies() {
        log.info("🧹 Starting retention policy enforcement");

        try {
            int deletedCount = vodService.enforceRetentionPolicies();

            if (deletedCount > 0) {
                log.info("✅ Retention policy enforcement completed - {} VODs soft deleted", deletedCount);
            } else {
                log.info("✅ Retention policy enforcement completed - No VODs exceeded retention period");
            }
        } catch (Exception e) {
            log.error("❌ Retention policy enforcement failed: {}", e.getMessage(), e);
        }
    }

    /**
     * Manual trigger for testing (can be called from admin endpoint)
     */
    public void runCleanupNow() {
        log.info("🧹 Manual VOD cleanup triggered");
        hardDeleteExpiredVods();
        enforceRetentionPolicies();
    }
}
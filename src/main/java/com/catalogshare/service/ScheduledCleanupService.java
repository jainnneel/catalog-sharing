package com.catalogshare.service;

import com.catalogshare.repository.BuyerSessionRepository;
import com.catalogshare.repository.ShareCodeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class ScheduledCleanupService {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledCleanupService.class);

    @Autowired
    private ShareCodeRepository shareCodeRepository;

    @Autowired
    private BuyerSessionRepository buyerSessionRepository;

    // Run every hour
    @Scheduled(fixedRate = 3600000)
    public void cleanupExpiredShareCodes() {
        try {
            logger.info("Starting cleanup of expired share codes");
            LocalDateTime now = LocalDateTime.now();
            shareCodeRepository.deactivateExpiredShareCodes(now);
            logger.info("Completed cleanup of expired share codes");
        } catch (Exception e) {
            logger.error("Error during share code cleanup", e);
        }
    }

    // Run every hour
    @Scheduled(fixedRate = 3600000)
    public void cleanupExpiredBuyerSessions() {
        try {
            logger.info("Starting cleanup of expired buyer sessions");
            LocalDateTime now = LocalDateTime.now();
            buyerSessionRepository.deactivateExpiredSessions(now);
            logger.info("Completed cleanup of expired buyer sessions");
        } catch (Exception e) {
            logger.error("Error during buyer session cleanup", e);
        }
    }

    // Run daily at 2 AM
    @Scheduled(cron = "0 0 2 * * ?")
    public void performDailyMaintenance() {
        try {
            logger.info("Starting daily maintenance tasks");
            
            // Additional cleanup or maintenance tasks can be added here
            // For example: archive old access logs, generate daily reports, etc.
            
            logger.info("Completed daily maintenance tasks");
        } catch (Exception e) {
            logger.error("Error during daily maintenance", e);
        }
    }
}
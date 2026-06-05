package com.javapplication.Java.config;

import com.javapplication.Java.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodically emails notifications created by database triggers (bill insert, full payment).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationEmailScheduler {

    private final NotificationService notificationService;

    @Scheduled(fixedDelay = 15000)
    public void sendPendingNotificationEmails() {
        try {
            notificationService.dispatchPendingEmails();
        } catch (Exception e) {
            log.warn("Notification email dispatch failed: {}", e.getMessage());
        }
    }
}

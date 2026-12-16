package com.ailearning.notificationservice.service;

import com.ailearning.notificationservice.event.NotificationEvent;
import com.ailearning.notificationservice.model.Notification;
import com.ailearning.notificationservice.delivery.NotificationDelivery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class NotificationProcessingService {

    private static final Logger log =
            LoggerFactory.getLogger(NotificationProcessingService.class);

    private final NotificationDelivery notificationDelivery;
    private final NotificationEmailDeliveryService emailDeliveryService;

    public NotificationProcessingService(
            NotificationDelivery notificationDelivery,
            NotificationEmailDeliveryService emailDeliveryService) {
        this.notificationDelivery = notificationDelivery;
        this.emailDeliveryService = emailDeliveryService;
    }

    public void process(NotificationEvent event) {
        if (event == null || !event.hasMinimumRequiredFields()) {
            throw new IllegalArgumentException(
                    "eventType and message are required"
            );
        }

        String eventId = (event.eventId() == null || event.eventId().isBlank())
                ? "evt-" + UUID.randomUUID()
                : event.eventId();

        String subject = (event.subject() == null || event.subject().isBlank())
                ? "Notification: " + event.eventType()
                : event.subject();

        Notification notification = new Notification(
                eventId,
                event.eventType(),
                event.recipientId(),
                event.recipientEmail(),
                subject,
                event.message(),
                Instant.now()
        );

        // 1. Persist or deliver in-app notification via configured NotificationDelivery.
        notificationDelivery.deliver(notification);

        // 2. Attempt email delivery via Email API without failing in-app delivery if Email API is offline.
        if (event.recipientEmail() != null && !event.recipientEmail().isBlank()) {
            try {
                emailDeliveryService.sendNotificationEmail(
                        event.recipientEmail(),
                        subject,
                        event.message()
                );
                log.info("Email notification sent through Email API. eventId={}", eventId);
            } catch (Exception ex) {
                log.warn("Email API delivery skipped/unavailable for eventId={}: {}", eventId, ex.getMessage());
            }
        } else {
            log.info("Email delivery skipped because recipient email is missing. eventId={}", eventId);
        }

        log.info("Notification handled. eventType={}, eventId={}", event.eventType(), eventId);
    }
}

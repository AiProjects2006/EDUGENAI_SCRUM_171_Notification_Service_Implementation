package com.ailearning.notificationservice.api;

import com.ailearning.notificationservice.event.NotificationEvent;
import com.ailearning.notificationservice.model.NotificationEntity;
import com.ailearning.notificationservice.repository.NotificationRepository;
import com.ailearning.notificationservice.service.NotificationProcessingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(originPatterns = "http://localhost:*")
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final NotificationProcessingService processingService;

    public NotificationController(
            NotificationRepository notificationRepository,
            NotificationProcessingService processingService) {
        this.notificationRepository = notificationRepository;
        this.processingService = processingService;
    }

    @GetMapping
    public List<NotificationEntity> getAllNotifications(
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String recipientId) {
        List<NotificationEntity> all = (recipientId != null && !recipientId.isBlank())
                ? notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId)
                : notificationRepository.findAllByOrderByCreatedAtDesc();

        if (eventType == null || eventType.isBlank() || "ALL".equalsIgnoreCase(eventType)) {
            return all;
        }
        return all.stream()
                .filter(n -> eventType.equalsIgnoreCase(n.getEventType()))
                .toList();
    }

    @GetMapping("/stats")
    public Map<String, Object> getNotificationStats() {
        List<NotificationEntity> all = notificationRepository.findAllByOrderByCreatedAtDesc();
        long total = all.size();
        long readCount = all.stream().filter(NotificationEntity::isRead).count();
        long unreadCount = total - readCount;
        long broadcasts = all.stream()
                .filter(n -> n.getRecipientId() != null && (
                        "ALL".equalsIgnoreCase(n.getRecipientId())
                                || "STUDENTS".equalsIgnoreCase(n.getRecipientId())
                                || "CREATORS".equalsIgnoreCase(n.getRecipientId())))
                .count();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", total);
        stats.put("delivered", total);
        stats.put("read", readCount);
        stats.put("unread", unreadCount);
        stats.put("broadcasts", broadcasts);
        stats.put("readRate", total > 0 ? Math.round((readCount * 100.0) / total) : 0);
        return stats;
    }

    @GetMapping("/{recipientId}")
    public List<NotificationEntity> getNotifications(
            @PathVariable String recipientId,
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "true") boolean includeBroadcasts) {

        if (!includeBroadcasts) {
            return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId);
        }

        Set<String> targets = new LinkedHashSet<>();
        targets.add(recipientId);
        targets.add("ALL");
        if (role == null || role.isBlank() || "STUDENT".equalsIgnoreCase(role)) {
            targets.add("STUDENTS");
        }
        if ("CONTENT_CREATOR".equalsIgnoreCase(role) || "CREATOR".equalsIgnoreCase(role)) {
            targets.add("CREATORS");
        }
        if ("ADMIN".equalsIgnoreCase(role)) {
            targets.add("ADMINS");
        }
        return notificationRepository.findByRecipientIdInOrderByCreatedAtDesc(targets);
    }

    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendNotification(@RequestBody NotificationEvent event) {
        if (event == null || !event.hasMinimumRequiredFields()) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "status", "ERROR",
                            "message", "eventType and message are required"
                    ));
        }

        String resolvedEventId = (event.eventId() == null || event.eventId().isBlank())
                ? "ntf-" + UUID.randomUUID()
                : event.eventId();
        String resolvedRecipient = (event.recipientId() == null || event.recipientId().isBlank())
                ? "ALL"
                : event.recipientId();
        String resolvedSubject = (event.subject() == null || event.subject().isBlank())
                ? "Platform Update"
                : event.subject();

        NotificationEvent normalized = new NotificationEvent(
                resolvedEventId,
                event.eventType(),
                resolvedRecipient,
                event.recipientEmail(),
                resolvedSubject,
                event.message(),
                event.occurredAt() != null ? event.occurredAt() : Instant.now(),
                event.data()
        );

        processingService.process(normalized);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "DELIVERED");
        response.put("eventId", resolvedEventId);
        response.put("recipientId", resolvedRecipient);
        response.put("subject", resolvedSubject);
        response.put("message", "Notification delivered and saved.");
        response.put("createdAt", Instant.now().toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{id}/read")
    public NotificationEntity markAsRead(
            @PathVariable Long id,
            @RequestParam(required = false) String recipientId) {

        NotificationEntity notification;
        if (recipientId != null && !recipientId.isBlank()) {
            notification = notificationRepository.findByIdAndRecipientId(id, recipientId)
                    .orElseGet(() -> notificationRepository.findById(id)
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.NOT_FOUND, "Notification not found")));
        } else {
            notification = notificationRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Notification not found"));
        }

        notification.markAsRead();
        return notificationRepository.save(notification);
    }

    @PatchMapping("/{recipientId}/read-all")
    public Map<String, Object> markAllAsRead(
            @PathVariable String recipientId,
            @RequestParam(required = false) String role) {
        List<NotificationEntity> items = getNotifications(recipientId, role, true);
        int updated = 0;
        for (NotificationEntity entity : items) {
            if (!entity.isRead()) {
                entity.markAsRead();
                notificationRepository.save(entity);
                updated++;
            }
        }
        return Map.of("status", "OK", "markedRead", updated);
    }
}

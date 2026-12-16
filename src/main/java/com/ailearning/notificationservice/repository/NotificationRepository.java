package com.ailearning.notificationservice.repository;

import com.ailearning.notificationservice.model.NotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository
        extends JpaRepository<NotificationEntity, Long> {

    List<NotificationEntity> findAllByOrderByCreatedAtDesc();

    List<NotificationEntity> findByRecipientIdOrderByCreatedAtDesc(
            String recipientId
    );

    List<NotificationEntity> findByRecipientIdInOrderByCreatedAtDesc(
            Collection<String> recipientIds
    );

    Optional<NotificationEntity> findByIdAndRecipientId(
            Long id,
            String recipientId
    );
}

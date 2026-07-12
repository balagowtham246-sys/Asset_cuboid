package com.assetflow.service;

import com.assetflow.entity.ActivityLogEntity;
import com.assetflow.entity.NotificationEntity;
import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.repository.ActivityLogRepository;
import com.assetflow.repository.NotificationRepository;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationService {
  private final NotificationRepository notificationRepository;
  private final ActivityLogRepository activityLogRepository;

  public NotificationService(NotificationRepository notificationRepository, ActivityLogRepository activityLogRepository) {
    this.notificationRepository = notificationRepository;
    this.activityLogRepository = activityLogRepository;
  }

  public Notification ingest(EventRequest event) {
    NotificationEntity notification = new NotificationEntity(null, event.recipientEmployeeId(),
        event.type(), event.title(), event.body(), false, Instant.now());
    notification = notificationRepository.save(notification);
    
    logActivity(event.actorEmployeeId(), event.type(), event.entityType(), event.entityId());

    return publicNotification(notification);
  }

  public ActivityLog logActivity(Long actorEmployeeId, String action, String entityType, Long entityId) {
    ActivityLogEntity log = new ActivityLogEntity(null, actorEmployeeId, action, entityType, entityId, Instant.now());
    log = activityLogRepository.save(log);
    return publicLog(log);
  }

  public List<Notification> notifications(long recipientEmployeeId) {
    return notificationRepository.findByRecipientEmployeeId(recipientEmployeeId).stream()
        .map(this::publicNotification)
        .sorted(Comparator.comparing(Notification::createdAt).reversed())
        .toList();
  }

  public Notification markRead(long id) {
    NotificationEntity n = notificationRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found."));
    n.setRead(true);
    n = notificationRepository.save(n);
    return publicNotification(n);
  }

  public List<ActivityLog> logs() {
    return activityLogRepository.findAll().stream()
        .map(this::publicLog)
        .sorted(Comparator.comparing(ActivityLog::createdAt).reversed())
        .toList();
  }

  private Notification publicNotification(NotificationEntity entity) {
    return new Notification(entity.getId(), entity.getRecipientEmployeeId(), entity.getType(),
        entity.getTitle(), entity.getBody(), entity.isRead(), entity.getCreatedAt());
  }

  private ActivityLog publicLog(ActivityLogEntity entity) {
    return new ActivityLog(entity.getId(), entity.getActorEmployeeId(), entity.getAction(),
        entity.getEntityType(), entity.getEntityId(), entity.getCreatedAt());
  }
}

package com.assetflow.controller;

import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.service.NotificationService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class NotificationController {
  private final NotificationService notificationService;

  public NotificationController(NotificationService notificationService) {
    this.notificationService = notificationService;
  }

  @PostMapping("/events")
  @ResponseStatus(HttpStatus.CREATED)
  public Notification ingest(@RequestBody EventRequest event) {
    return notificationService.ingest(event);
  }

  @GetMapping("/notifications")
  public List<Notification> notifications(@RequestParam(name = "recipientEmployeeId") long recipientEmployeeId) {
    return notificationService.notifications(recipientEmployeeId);
  }

  @PatchMapping("/notifications/{id}/read")
  public Notification markRead(@PathVariable("id") long id) {
    return notificationService.markRead(id);
  }

  @GetMapping("/activity-logs")
  public List<ActivityLog> logs() {
    return notificationService.logs();
  }
}

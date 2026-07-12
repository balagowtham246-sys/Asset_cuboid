package com.assetflow.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notifications")
public class NotificationEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "recipient_employee_id", nullable = false)
  private long recipientEmployeeId;

  @Column(nullable = false)
  private String type;

  @Column(nullable = false)
  private String title;

  @Column(nullable = false)
  private String body;

  @Column(name = "is_read", nullable = false)
  private boolean read;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  public NotificationEntity() {}

  public NotificationEntity(Long id, long recipientEmployeeId, String type, String title, String body, boolean read, Instant createdAt) {
    this.id = id;
    this.recipientEmployeeId = recipientEmployeeId;
    this.type = type;
    this.title = title;
    this.body = body;
    this.read = read;
    this.createdAt = createdAt;
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public long getRecipientEmployeeId() { return recipientEmployeeId; }
  public void setRecipientEmployeeId(long recipientEmployeeId) { this.recipientEmployeeId = recipientEmployeeId; }
  public String getType() { return type; }
  public void setType(String type) { this.type = type; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getBody() { return body; }
  public void setBody(String body) { this.body = body; }
  public boolean isRead() { return read; }
  public void setRead(boolean read) { this.read = read; }
  public Instant getCreatedAt() { return createdAt; }
  public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}

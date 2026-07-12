package com.assetflow.entity;

import com.assetflow.model.AssetFlowModels.*;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "maintenance_requests")
public class MaintenanceEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "asset_tag", nullable = false)
  private String assetTag;

  @Column(name = "issue_description", nullable = false)
  private String issue;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private MaintenancePriority priority;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private MaintenanceStatus status;

  @Column(name = "approved_by_employee_id")
  private Long approverId;

  @Column(name = "technician_employee_id")
  private Long technicianId;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  public MaintenanceEntity() {}

  public MaintenanceEntity(Long id, String assetTag, String issue, MaintenancePriority priority, MaintenanceStatus status, Long approverId, Long technicianId, Instant createdAt) {
    this.id = id;
    this.assetTag = assetTag;
    this.issue = issue;
    this.priority = priority;
    this.status = status;
    this.approverId = approverId;
    this.technicianId = technicianId;
    this.createdAt = createdAt;
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getAssetTag() { return assetTag; }
  public void setAssetTag(String assetTag) { this.assetTag = assetTag; }
  public String getIssue() { return issue; }
  public void setIssue(String issue) { this.issue = issue; }
  public MaintenancePriority getPriority() { return priority; }
  public void setPriority(MaintenancePriority priority) { this.priority = priority; }
  public MaintenanceStatus getStatus() { return status; }
  public void setStatus(MaintenanceStatus status) { this.status = status; }
  public Long getApproverId() { return approverId; }
  public void setApproverId(Long approverId) { this.approverId = approverId; }
  public Long getTechnicianId() { return technicianId; }
  public void setTechnicianId(Long technicianId) { this.technicianId = technicianId; }
  public Instant getCreatedAt() { return createdAt; }
  public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}

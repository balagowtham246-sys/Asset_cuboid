package com.assetflow.entity;

import com.assetflow.model.AssetFlowModels.*;
import jakarta.persistence.*;

@Entity
@Table(name = "audit_results")
public class AuditResultEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "audit_cycle_id")
  private Long auditCycleId;

  @Column(name = "asset_id", nullable = false)
  private long assetId;

  @Column(name = "asset_tag", nullable = false)
  private String assetTag;

  @Column(name = "auditor_employee_id", nullable = false)
  private long auditorId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private AuditResultStatus result;

  private String notes;

  @Column(nullable = false)
  private boolean locked;

  public AuditResultEntity() {}

  public AuditResultEntity(Long id, Long auditCycleId, long assetId, String assetTag, long auditorId, AuditResultStatus result, String notes, boolean locked) {
    this.id = id;
    this.auditCycleId = auditCycleId;
    this.assetId = assetId;
    this.assetTag = assetTag;
    this.auditorId = auditorId;
    this.result = result;
    this.notes = notes;
    this.locked = locked;
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getAuditCycleId() { return auditCycleId; }
  public void setAuditCycleId(Long auditCycleId) { this.auditCycleId = auditCycleId; }
  public long getAssetId() { return assetId; }
  public void setAssetId(long assetId) { this.assetId = assetId; }
  public String getAssetTag() { return assetTag; }
  public void setAssetTag(String assetTag) { this.assetTag = assetTag; }
  public long getAuditorId() { return auditorId; }
  public void setAuditorId(long auditorId) { this.auditorId = auditorId; }
  public AuditResultStatus getResult() { return result; }
  public void setResult(AuditResultStatus result) { this.result = result; }
  public String getNotes() { return notes; }
  public void setNotes(String notes) { this.notes = notes; }
  public boolean isLocked() { return locked; }
  public void setLocked(boolean locked) { this.locked = locked; }
}

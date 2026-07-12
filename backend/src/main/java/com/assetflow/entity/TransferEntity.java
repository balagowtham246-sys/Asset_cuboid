package com.assetflow.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "transfer_requests")
public class TransferEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "asset_id", nullable = false)
  private long assetId;

  @Column(name = "requested_by", nullable = false)
  private String requestedBy;

  @Column(name = "requested_to", nullable = false)
  private String requestedTo;

  @Column(nullable = false)
  private String status;

  private String reason;

  public TransferEntity() {}

  public TransferEntity(Long id, long assetId, String requestedBy, String requestedTo, String status, String reason) {
    this.id = id;
    this.assetId = assetId;
    this.requestedBy = requestedBy;
    this.requestedTo = requestedTo;
    this.status = status;
    this.reason = reason;
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public long getAssetId() { return assetId; }
  public void setAssetId(long assetId) { this.assetId = assetId; }
  public String getRequestedBy() { return requestedBy; }
  public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }
  public String getRequestedTo() { return requestedTo; }
  public void setRequestedTo(String requestedTo) { this.requestedTo = requestedTo; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public String getReason() { return reason; }
  public void setReason(String reason) { this.reason = reason; }
}
